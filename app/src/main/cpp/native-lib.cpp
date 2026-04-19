#include <jni.h>
#include <string>
#include <vector>
#include <sstream>
#include "burst_pipeline.h"

static std::string g_lastMetadata = "{}";

extern "C"
JNIEXPORT jstring JNICALL
Java_com_harrowhaus_smartcam_nativebridge_NativeBridge_nativeGetVersion(
        JNIEnv* env,
        jobject /* this */) {
    std::string version = "smartcam_native 0.1.0";
    return env->NewStringUTF(version.c_str());
}

extern "C"
JNIEXPORT jobject JNICALL
Java_com_harrowhaus_smartcam_nativebridge_NativeBridge_nativeScoreFrame(
        JNIEnv* env,
        jobject /* this */,
        jlong frameId,
        jint width,
        jint height,
        jint stride,
        jbyteArray yPlaneData) {
    
    jbyte* bytes = env->GetByteArrayElements(yPlaneData, nullptr);
    smartcam::FrameView view{width, height, stride, reinterpret_cast<const uint8_t*>(bytes)};
    
    smartcam::BurstPipeline pipeline;
    auto score = pipeline.scoreFrame(view);
    
    env->ReleaseByteArrayElements(yPlaneData, bytes, JNI_ABORT);
    
    jclass cls = env->FindClass("com/harrowhaus/smartcam/score/FrameScore");
    jmethodID constructor = env->GetMethodID(cls, "<init>", "(JDDDD)V");
    return env->NewObject(cls, constructor, frameId, score.sharpness, score.motionRisk, score.clippingRisk, score.exposureFitness);
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_harrowhaus_smartcam_nativebridge_NativeBridge_nativeGetLastProcessMetadata(JNIEnv* env, jobject) {
    return env->NewStringUTF(g_lastMetadata.c_str());
}

extern "C"
JNIEXPORT jbyteArray JNICALL
Java_com_harrowhaus_smartcam_nativebridge_NativeBridge_nativeProcessBurst(
        JNIEnv* env,
        jobject /* this */,
        jint mode,
        jint format,
        jint cfaPattern,
        jint width,
        jint height,
        jint yStride,
        jint uStride,
        jint vStride,
        jint uPixelStride,
        jint vPixelStride,
        jobjectArray targetFramesY,
        jobjectArray targetFramesU,
        jobjectArray targetFramesV,
        jfloatArray targetGyroPitch,
        jfloatArray targetGyroYaw) {
    
    jsize frameCount = env->GetArrayLength(targetFramesY);
    if (frameCount == 0) return nullptr;

    jfloat* gyroPitches = env->GetFloatArrayElements(targetGyroPitch, nullptr);
    jfloat* gyroYaws = env->GetFloatArrayElements(targetGyroYaw, nullptr);

    std::vector<smartcam::FrameView> framesY;
    std::vector<jbyte*> lockedBytesY;
    std::vector<std::vector<uint8_t>> tempYuvBuffers;
    smartcam::BurstPipeline pipeline;

    for (jsize i = 0; i < frameCount; ++i) {
        jbyteArray arr = (jbyteArray) env->GetObjectArrayElement(targetFramesY, i);
        jbyte* bytes = env->GetByteArrayElements(arr, nullptr);
        lockedBytesY.push_back(bytes);
        if (format == 2) { // RAW_SENSOR
            tempYuvBuffers.emplace_back(width * height * 3 / 2);
            smartcam::FrameView rawView{width, height, yStride, reinterpret_cast<const uint8_t*>(bytes)};
            smartcam::FrameView yuvView{width, height, width, tempYuvBuffers.back().data()};
            
            // Apply better default WB gains and mode-specific exposure boost
            float rGain = 2.0f;
            float gGain = 1.15f;
            float bGain = 1.6f;
            float exposureBoost = 1.0f;
            int blackLevel = 42;
            
            if (mode == 1) exposureBoost = 2.0f; // HDR
            else if (mode == 2) exposureBoost = 4.0f; // LOW_LIGHT
            
            pipeline.debayerToYUV(rawView, yuvView, cfaPattern, rGain, gGain, bGain, exposureBoost, blackLevel);
            framesY.push_back(yuvView);
        } else {
            framesY.push_back({width, height, yStride, reinterpret_cast<const uint8_t*>(bytes)});
        }
        env->DeleteLocalRef(arr);
    }

    int bestRefIdx = 0;
    double bestScore = -1.0;
    for (size_t i = 0; i < framesY.size(); ++i) {
        auto score = pipeline.scoreFrame(framesY[i]);
        if (score.sharpness > bestScore) {
            bestScore = score.sharpness;
            bestRefIdx = static_cast<int>(i);
        }
    }

    const auto& referenceY = framesY[bestRefIdx];

    std::vector<smartcam::AlignmentResult> alignments;
    for (size_t i = 0; i < framesY.size(); ++i) {
        if (i == static_cast<size_t>(bestRefIdx)) {
            alignments.push_back({0, 0, 1.0});
        } else {
            // pass gyro data for this frame (integrated from ref to target)
            alignments.push_back(pipeline.alignFrames(referenceY, framesY[i], gyroPitches[i], gyroYaws[i]));
        }
    }

    // Allocate output buffer for full NV21: Y (w*h) + UV interleaved (w*h/2)
    size_t nv21Size = width * height * 3 / 2;
    std::vector<uint8_t> outBuffer(nv21Size, 0);
    
    // 1. Merge Y plane
    smartcam::FrameView outputYView{width, height, width, outBuffer.data()}; // Use 'width' as stride for compacted output
    if (mode == 1) { // BurstMode.HDR = 1
        pipeline.mergeExposureFusion(referenceY, framesY, alignments, outputYView);
    } else {
        pipeline.mergeFrames(referenceY, framesY, alignments, outputYView);
    }

    // 2. Merge UV plane (especially important for low light noise reduction)
    if (format == 2) { // RAW path
        pipeline.mergeChroma(referenceY, framesY, alignments, outputYView);
    }

    // 3. Finishing on Y
    pipeline.applyToneAndColor(outputYView);
    pipeline.applyLocalContrast(outputYView);
    pipeline.applyMildSharpening(outputYView);

    // 4. Copy U/V for YUV path (already merged/ready for RAW path)
    if (format != 2) {
        uint8_t* outUV = outBuffer.data() + (width * height);
        jbyteArray refUArr = (jbyteArray) env->GetObjectArrayElement(targetFramesU, bestRefIdx);
        jbyteArray refVArr = (jbyteArray) env->GetObjectArrayElement(targetFramesV, bestRefIdx);
        jbyte* refUBytes = env->GetByteArrayElements(refUArr, nullptr);
        jbyte* refVBytes = env->GetByteArrayElements(refVArr, nullptr);

        int uvWidth = width / 2;
        int uvHeight = height / 2;

        for (int row = 0; row < uvHeight; ++row) {
            for (int col = 0; col < uvWidth; ++col) {
                int uIdx = row * uStride + col * uPixelStride;
                int vIdx = row * vStride + col * vPixelStride;
                outUV[row * width + col * 2] = static_cast<uint8_t>(refVBytes[vIdx]);
                outUV[row * width + col * 2 + 1] = static_cast<uint8_t>(refUBytes[uIdx]);
            }
        }
        env->ReleaseByteArrayElements(refUArr, refUBytes, JNI_ABORT);
        env->ReleaseByteArrayElements(refVArr, refVBytes, JNI_ABORT);
        env->DeleteLocalRef(refUArr);
        env->DeleteLocalRef(refVArr);
    }

    // Populate metadata for inspection
    std::stringstream ss;
    ss << "{ \"bestRefIdx\": " << bestRefIdx << ", \"alignments\": [";
    for (size_t i = 0; i < alignments.size(); ++i) {
        ss << "{\"dx\":" << alignments[i].dx << ",\"dy\":" << alignments[i].dy << ",\"conf\":" << alignments[i].confidence << "}";
        if (i < alignments.size() - 1) ss << ",";
    }
    ss << "] }";
    g_lastMetadata = ss.str();

    // Return full NV21 result
    jbyteArray result = env->NewByteArray(nv21Size);
    env->SetByteArrayRegion(result, 0, nv21Size, reinterpret_cast<const jbyte*>(outBuffer.data()));

    // Clean up Y planes
    for (jsize i = 0; i < frameCount; ++i) {
        jbyteArray arr = (jbyteArray) env->GetObjectArrayElement(targetFramesY, i);
        env->ReleaseByteArrayElements(arr, lockedBytesY[i], JNI_ABORT);
        env->DeleteLocalRef(arr);
    }

    env->ReleaseFloatArrayElements(targetGyroPitch, gyroPitches, JNI_ABORT);
    env->ReleaseFloatArrayElements(targetGyroYaw, gyroYaws, JNI_ABORT);

    return result;
}

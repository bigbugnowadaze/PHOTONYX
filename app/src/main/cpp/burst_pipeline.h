#pragma once

#include <cstdint>
#include <string>
#include <vector>

namespace smartcam {

struct FrameView {
    int width = 0;
    int height = 0;
    int stride = 0;
    const uint8_t* data = nullptr;
};

struct ScoreResult {
    double sharpness = 0.0;
    double motionRisk = 0.0;
    double clippingRisk = 0.0;
    double exposureFitness = 0.0;
};

struct AlignmentResult {
    int dx = 0;
    int dy = 0;
    double confidence = 0.0; // 0.0 to 1.0
    double affine[6] = {1.0, 0.0, 0.0, 0.0, 1.0, 0.0}; // 2x3 matrix: [a, b, tx, c, d, ty]
};

struct TileAlignment {
    int tx, ty; // tile coordinates (0, 1, etc)
    int dx, dy;
    double confidence;
}; // 0.0 to 1.0

class BurstPipeline {
public:
    ScoreResult scoreFrame(const FrameView& frame) const;
    
    // Deterministic alignment baseline (translation only)
    AlignmentResult alignFrames(const FrameView& reference, const FrameView& target, float gyroPitch = 0.0f, float gyroYaw = 0.0f) const;
    
    // Deterministic merge baseline (robust averaging)
    // Output must be pre-allocated and match the dimensions of reference.
    void mergeFrames(const FrameView& reference, 
                     const std::vector<FrameView>& targets, 
                     const std::vector<AlignmentResult>& alignments, 
                     FrameView& output) const;

    void mergeExposureFusion(const FrameView& reference,
                             const std::vector<FrameView>& targets,
                             const std::vector<AlignmentResult>& alignments,
                             FrameView& output) const;

    void mergeChroma(const FrameView& reference,
                     const std::vector<FrameView>& targets,
                     const std::vector<AlignmentResult>& alignments,
                     FrameView& output) const;

    // Tone mapping and finishing baseline
    void debayerToYUV(const FrameView& raw, FrameView& yuv, int cfaPattern,
                      float rGain = 2.0f, float gGain = 1.15f, float bGain = 1.6f,
                      float exposureBoost = 1.0f, int blackLevel = 42) const;
    void applyToneAndColor(FrameView& frame) const;
    void applyMildSharpening(FrameView& frame) const;
    void applyLocalContrast(FrameView& frame) const;

    // Export and Debug
    bool saveDebugPgm(const FrameView& frame, const std::string& filepath) const;

    std::string describe() const;
};

} // namespace smartcam

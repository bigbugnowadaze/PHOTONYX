#include "../app/src/main/cpp/burst_pipeline.h"

#include <cassert>
#include <cstdint>
#include <iostream>
#include <vector>

int main() {
    smartcam::BurstPipeline pipeline;

    std::vector<uint8_t> sharp(8 * 8, 32);
    for (int y = 0; y < 8; ++y) {
        for (int x = 4; x < 8; ++x) {
            sharp[y * 8 + x] = 224;
        }
    }

    std::vector<uint8_t> flat(8 * 8, 128);

    smartcam::FrameView sharpFrame{8, 8, 8, sharp.data()};
    smartcam::FrameView flatFrame{8, 8, 8, flat.data()};

    auto sharpScore = pipeline.scoreFrame(sharpFrame);
    auto flatScore = pipeline.scoreFrame(flatFrame);

    assert(sharpScore.sharpness > flatScore.sharpness);
    assert(flatScore.exposureFitness > 0.9);
    assert(sharpScore.clippingRisk >= 0.0);

    std::cout << pipeline.describe() << "\n";
    std::cout << "sharpness(sharp)=" << sharpScore.sharpness << "\n";
    std::cout << "sharpness(flat)=" << flatScore.sharpness << "\n";
    
    // Test Alignment & Merge
    std::vector<uint8_t> ref(32 * 32, 128);
    std::vector<uint8_t> tgt(32 * 32, 128);
    // Draw a box in the center of ref
    for(int y=12; y<20; ++y) {
        for(int x=12; x<20; ++x) {
            ref[y * 32 + x] = 200;
        }
    }
    // Draw the same box shifted by dx=2, dy=1 in tgt
    for(int y=13; y<21; ++y) {
        for(int x=14; x<22; ++x) {
            tgt[y * 32 + x] = 200;
        }
    }
    // add an outlier to tgt
    tgt[16 * 32 + 16] = 0; 

    smartcam::FrameView refFrame{32, 32, 32, ref.data()};
    smartcam::FrameView tgtFrame{32, 32, 32, tgt.data()};

    auto alignRes = pipeline.alignFrames(refFrame, tgtFrame);
    assert(alignRes.dx == 2);
    assert(alignRes.dy == 1);
    assert(alignRes.confidence > 0.5);

    std::vector<uint8_t> out(32 * 32, 0);
    smartcam::FrameView outFrame{32, 32, 32, out.data()};
    pipeline.mergeFrames(refFrame, {tgtFrame}, {alignRes}, outFrame);

    // Center pixel of the box in ref is (15,15) -> 200.
    // The merge should combine them.
    assert(outFrame.data[15 * 32 + 15] == 200);

    // Test Tone Curve
    pipeline.applyToneAndColor(outFrame);
    // Values should be modified by the LUT. A value of 200 (~0.78) will be mapped slightly differently.
    assert(outFrame.data[15 * 32 + 15] > 0 && outFrame.data[15 * 32 + 15] <= 255);

    // Test Sharpening
    pipeline.applyMildSharpening(outFrame);

    // Test Export
    bool saved = pipeline.saveDebugPgm(outFrame, "test_output.pgm");
    assert(saved);

    std::cout << "PASS\n";
    return 0;
}

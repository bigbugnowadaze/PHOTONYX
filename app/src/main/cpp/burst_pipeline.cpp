#include "burst_pipeline.h"

#include <algorithm>
#include <cmath>
#include <fstream>
#include <numeric>
#include <sstream>

namespace smartcam {
namespace {

double clamp01(double value) {
    return std::max(0.0, std::min(1.0, value));
}

} // namespace

ScoreResult BurstPipeline::scoreFrame(const FrameView& frame) const {
    ScoreResult result{};

    if (frame.data == nullptr || frame.width <= 2 || frame.height <= 2 || frame.stride < frame.width) {
        return result;
    }

    double gradientSum = 0.0;
    double clipCount = 0.0;
    double midtoneCount = 0.0;
    double sampleCount = 0.0;

    for (int y = 1; y < frame.height - 1; ++y) {
        const uint8_t* row = frame.data + (y * frame.stride);
        const uint8_t* rowPrev = frame.data + ((y - 1) * frame.stride);
        const uint8_t* rowNext = frame.data + ((y + 1) * frame.stride);

        for (int x = 1; x < frame.width - 1; ++x) {
            const int center = row[x];
            const int dx = std::abs(int(row[x + 1]) - int(row[x - 1]));
            const int dy = std::abs(int(rowNext[x]) - int(rowPrev[x]));
            gradientSum += double(dx + dy);

            if (center >= 250 || center <= 4) {
                clipCount += 1.0;
            }
            if (center >= 64 && center <= 192) {
                midtoneCount += 1.0;
            }
            sampleCount += 1.0;
        }
    }

    if (sampleCount <= 0.0) {
        return result;
    }

    const double avgGradient = gradientSum / sampleCount;
    result.sharpness = clamp01(avgGradient / 64.0);
    result.clippingRisk = clamp01(clipCount / sampleCount);
    result.exposureFitness = clamp01(midtoneCount / sampleCount);

    // Motion risk is placeholder until multi-frame scoring exists.
    // Keep low for now so the metric is explicitly non-authoritative.
    result.motionRisk = 0.15;

    return result;
}

AlignmentResult BurstPipeline::alignFrames(const FrameView& reference, const FrameView& target, float gyroPitch, float gyroYaw) const {
    AlignmentResult result{};
    if (reference.width != target.width || reference.height != target.height || reference.width <= 128 || reference.height <= 128) {
        return result;
    }

    const float fovRad = 1.13f; 
    int gyroPriorDx = -static_cast<int>((gyroYaw / fovRad) * reference.width);
    int gyroPriorDy = static_cast<int>((gyroPitch / fovRad) * reference.height);

    // Robust multi-tile search (3x3 grid)
    const int searchRange = 24;
    const int blockW = 64;
    const int blockH = 64;
    
    struct Tile { int cx, cy; };
    std::vector<Tile> tiles;
    for (int iy = 1; iy <= 3; ++iy) {
        for (int ix = 1; ix <= 3; ++ix) {
            tiles.push_back({ix * reference.width / 4, iy * reference.height / 4});
        }
    }

    std::vector<int> dxs, dys;
    std::vector<double> confs;

    for (const auto& tile : tiles) {
        int bestSAD = 255 * blockW * blockH;
        int tileDx = gyroPriorDx;
        int tileDy = gyroPriorDy;

        // Coarse-to-fine or skipped search for speed
        for (int dy = -searchRange; dy <= searchRange; dy += 2) {
            int ty = tile.cy + gyroPriorDy + dy;
            if (ty - blockH/2 < 0 || ty + blockH/2 >= target.height) continue;

            for (int dx = -searchRange; dx <= searchRange; dx += 2) {
                int tx = tile.cx + gyroPriorDx + dx;
                if (tx - blockW/2 < 0 || tx + blockW/2 >= target.width) continue;

                int sad = 0;
                for (int by = -blockH/2; by < blockH/2; by += 4) {
                    const uint8_t* refRow = reference.data + ((tile.cy + by) * reference.stride);
                    const uint8_t* tgtRow = target.data + ((ty + by) * target.stride);
                    for (int bx = -blockW/2; bx < blockW/2; bx += 4) {
                        sad += std::abs(int(refRow[tile.cx + bx]) - int(tgtRow[tx + bx]));
                    }
                }
                if (sad < bestSAD) {
                    bestSAD = sad;
                    tileDx = gyroPriorDx + dx;
                    tileDy = gyroPriorDy + dy;
                }
            }
        }
        
        // Refine at bestSAD (1x1 search)
        int refinedSAD = bestSAD;
        int refinedDx = tileDx;
        int refinedDy = tileDy;
        for (int dy = -1; dy <= 1; ++dy) {
            for (int dx = -1; dx <= 1; ++dx) {
                int tx = tile.cx + refinedDx + dx;
                int ty = tile.cy + refinedDy + dy;
                if (tx - blockW/2 < 0 || tx + blockW/2 >= target.width || ty - blockH/2 < 0 || ty + blockH/2 >= target.height) continue;
                int sad = 0;
                for (int by = -blockH/2; by < blockH/2; by += 2) {
                    const uint8_t* refRow = reference.data + ((tile.cy + by) * reference.stride);
                    const uint8_t* tgtRow = target.data + ((ty + by) * target.stride);
                    for (int bx = -blockW/2; bx < blockW/2; bx += 2) {
                        sad += std::abs(int(refRow[tile.cx + bx]) - int(tgtRow[tx + bx]));
                    }
                }
                if (sad < refinedSAD) {
                    refinedSAD = sad;
                    refinedDx += dx;
                    refinedDy += dy;
                }
            }
        }
        
        const double maxTolerableSAD = 25.0 * (blockW/2) * (blockH/2);
        double confidence = (refinedSAD < maxTolerableSAD) ? (1.0 - (double(refinedSAD) / maxTolerableSAD)) : 0.0;
        
        if (confidence > 0.1) {
            dxs.push_back(refinedDx);
            dys.push_back(refinedDy);
            confs.push_back(confidence);
        }
    }

    if (dxs.empty()) {
        result.dx = gyroPriorDx;
        result.dy = gyroPriorDy;
        result.confidence = 0.0;
        result.affine[2] = gyroPriorDx;
        result.affine[5] = gyroPriorDy;
    } else {
        // Median-like consensus to reject outliers
        std::vector<int> sortedDx = dxs;
        std::vector<int> sortedDy = dys;
        std::sort(sortedDx.begin(), sortedDx.end());
        std::sort(sortedDy.begin(), sortedDy.end());
        int medianDx = sortedDx[sortedDx.size() / 2];
        int medianDy = sortedDy[sortedDy.size() / 2];

        double sumDx = 0, sumDy = 0, sumConf = 0;
        int validCount = 0;
        for (size_t i = 0; i < dxs.size(); ++i) {
            // Reject tiles that disagree with median by more than 8 pixels
            if (std::abs(dxs[i] - medianDx) > 8 || std::abs(dys[i] - medianDy) > 8) continue;
            sumDx += dxs[i] * confs[i];
            sumDy += dys[i] * confs[i];
            sumConf += confs[i];
            validCount++;
        }

        if (validCount > 0) {
            result.dx = static_cast<int>(sumDx / sumConf + (sumDx >= 0 ? 0.5 : -0.5));
            result.dy = static_cast<int>(sumDy / sumConf + (sumDy >= 0 ? 0.5 : -0.5));
            result.confidence = sumConf / tiles.size();
            result.affine[2] = result.dx;
            result.affine[5] = result.dy;
        } else {
            result.affine[2] = medianDx;
            result.affine[5] = medianDy;
            result.confidence = 0.1;
        }
    }

    return result;
}

void BurstPipeline::mergeFrames(const FrameView& reference, 
                                const std::vector<FrameView>& targets, 
                                const std::vector<AlignmentResult>& alignments, 
                                FrameView& output) const {
    if (reference.width != output.width || reference.height != output.height) {
        return;
    }

    const int w = reference.width;
    const int h = reference.height;

    std::vector<int> accumulator(w * h, 0);
    std::vector<int> counts(w * h, 0);

    for (int y = 0; y < h; ++y) {
        for (int x = 0; x < w; ++x) {
            accumulator[y * w + x] = reference.data[y * reference.stride + x];
            counts[y * w + x] = 1;
        }
    }

    for (size_t i = 0; i < targets.size(); ++i) {
        if (alignments[i].confidence < 0.2) continue;
        const auto& alignment = alignments[i];
        const auto& target = targets[i];

        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                double dtx = x + alignment.affine[2];
                double dty = y + alignment.affine[5];
                int tx = static_cast<int>(dtx + 0.5);
                int ty = static_cast<int>(dty + 0.5);

                if (tx >= 0 && tx < target.width && ty >= 0 && ty < target.height) {
                    int refVal = reference.data[y * reference.stride + x];
                    int tgtVal = target.data[ty * target.stride + tx];
                    
                    int diff = std::abs(refVal - tgtVal);
                    if (diff < 32) {
                        // Weighted merge: higher difference = lower weight
                        int weight = 32 - diff; 
                        accumulator[y * w + x] += tgtVal * weight;
                        counts[y * w + x] += weight;
                    }
                }
            }
        }
    }

    for (int y = 0; y < h; ++y) {
        uint8_t* outRow = const_cast<uint8_t*>(output.data + (y * output.stride));
        for (int x = 0; x < w; ++x) {
            outRow[x] = static_cast<uint8_t>(accumulator[y * w + x] / counts[y * w + x]);
        }
    }
}
void BurstPipeline::mergeChroma(const FrameView& reference,
                                 const std::vector<FrameView>& targets,
                                 const std::vector<AlignmentResult>& alignments,
                                 FrameView& output) const {
    // UV planes are in NV21 format: V, U, V, U... starting at reference.data + w*h
    const int w = reference.width;
    const int h = reference.height;
    const int uvW = w / 2;
    const int uvH = h / 2;

    const uint8_t* refUV = reference.data + (w * h);
    uint8_t* outUV = const_cast<uint8_t*>(output.data + (w * h));

    std::vector<int> accV(uvW * uvH, 0);
    std::vector<int> accU(uvW * uvH, 0);
    std::vector<int> counts(uvW * uvH, 0);

    for (int y = 0; y < uvH; ++y) {
        for (int x = 0; x < uvW; ++x) {
            accV[y * uvW + x] = refUV[y * w + x * 2];
            accU[y * uvW + x] = refUV[y * w + x * 2 + 1];
            counts[y * uvW + x] = 1;
        }
    }

    for (size_t i = 0; i < targets.size(); ++i) {
        if (alignments[i].confidence < 0.2) continue;
        const auto& alignment = alignments[i];
        const uint8_t* tgtUV = targets[i].data + (w * h);

        for (int y = 0; y < uvH; ++y) {
            for (int x = 0; x < uvW; ++x) {
                double dtx = x + alignment.affine[2] / 2.0;
                double dty = y + alignment.affine[5] / 2.0;
                int tx = static_cast<int>(dtx + 0.5);
                int ty = static_cast<int>(dty + 0.5);

                if (tx >= 0 && tx < uvW && ty >= 0 && ty < uvH) {
                    int refV = refUV[y * w + x * 2];
                    int tgtV = tgtUV[ty * w + tx * 2];
                    int diff = std::abs(refV - tgtV);
                    
                    if (diff < 20) {
                        int weight = 20 - diff;
                        accV[y * uvW + x] += tgtV * weight;
                        accU[y * uvW + x] += tgtUV[ty * w + tx * 2 + 1] * weight;
                        counts[y * uvW + x] += weight;
                    }
                }
            }
        }
    }

    for (int y = 0; y < uvH; ++y) {
        for (int x = 0; x < uvW; ++x) {
            int idx = y * uvW + x;
            outUV[y * w + x * 2] = static_cast<uint8_t>(accV[idx] / counts[idx]);
            outUV[y * w + x * 2 + 1] = static_cast<uint8_t>(accU[idx] / counts[idx]);
        }
    }
}

void BurstPipeline::mergeExposureFusion(const FrameView& reference,
                                         const std::vector<FrameView>& targets,
                                         const std::vector<AlignmentResult>& alignments,
                                         FrameView& output) const {
    if (reference.width != output.width || reference.height != output.height) return;

    const int w = reference.width;
    const int h = reference.height;

    // Well-exposedness weight LUT (Gaussian centered at 128)
    static float weightLut[256];
    static bool lutInited = false;
    if (!lutInited) {
        for (int i = 0; i < 256; ++i) {
            float dist = (i - 128.0f) / 128.0f; // -1.0 to 1.0
            weightLut[i] = std::max(0.05f, std::exp(-12.0f * dist * dist));
        }
        lutInited = true;
    }

    std::vector<float> accumulator(w * h, 0.0f);
    std::vector<float> totalWeights(w * h, 0.0f);

    for (int y = 0; y < h; ++y) {
        const uint8_t* refRow = reference.data + (y * reference.stride);
        for (int x = 0; x < w; ++x) {
            float wgt = weightLut[refRow[x]];
            accumulator[y * w + x] = refRow[x] * wgt;
            totalWeights[y * w + x] = wgt;
        }
    }

    for (size_t i = 0; i < targets.size(); ++i) {
        if (alignments[i].confidence < 0.2) continue;
        const auto& alignment = alignments[i];
        const auto& target = targets[i];

        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                double dtx = alignment.affine[0] * x + alignment.affine[1] * y + alignment.affine[2];
                double dty = alignment.affine[3] * x + alignment.affine[4] * y + alignment.affine[5];
                int tx = static_cast<int>(dtx + 0.5);
                int ty = static_cast<int>(dty + 0.5);

                if (tx >= 0 && tx < target.width && ty >= 0 && ty < target.height) {
                    int val = target.data[ty * target.stride + tx];
                    float wgt = weightLut[val] * alignment.confidence;
                    accumulator[y * w + x] += val * wgt;
                    totalWeights[y * w + x] += wgt;
                }
            }
        }
    }

    for (int y = 0; y < h; ++y) {
        uint8_t* outRow = const_cast<uint8_t*>(output.data + (y * output.stride));
        const uint8_t* refRow = reference.data + (y * reference.stride);
        for (int x = 0; x < w; ++x) {
            if (totalWeights[y * w + x] > 0.001f) {
                outRow[x] = static_cast<uint8_t>(accumulator[y * w + x] / totalWeights[y * w + x] + 0.5f);
            } else {
                outRow[x] = refRow[x];
            }
        }
    }
}

void BurstPipeline::debayerToYUV(const FrameView& raw, FrameView& yuv, int cfaPattern,
                                 float rGain, float gGain, float bGain,
                                 float exposureBoost, int blackLevel) const {
    if (!raw.data || !yuv.data || raw.width != yuv.width || raw.height != yuv.height) return;

    const uint16_t* rawData = reinterpret_cast<const uint16_t*>(raw.data);
    uint8_t* yPtr = const_cast<uint8_t*>(yuv.data);
    uint8_t* uvPtr = const_cast<uint8_t*>(yuv.data) + (yuv.width * yuv.height);

    int w = yuv.width;
    int h = yuv.height;
    int rawStride = raw.stride / 2;

    auto readRaw = [&](int yy, int xx) -> int {
        yy = std::clamp(yy, 0, h - 1);
        xx = std::clamp(xx, 0, w - 1);
        int val = rawData[yy * rawStride + xx];
        // Subtract black level
        return std::max(0, val - blackLevel);
    };

    // 1. Compute Y (Luma) for every pixel
    for (int y = 0; y < h; ++y) {
        for (int x = 0; x < w; ++x) {
            float r, g, b;
            bool isEvenRow = (y % 2 == 0);
            bool isEvenCol = (x % 2 == 0);
            
            int color = 1; // 0=R, 1=G, 2=B
            if (cfaPattern == 0) { // RGGB
                if (isEvenRow && isEvenCol) color = 0;
                else if (!isEvenRow && !isEvenCol) color = 2;
            } else if (cfaPattern == 1) { // GRBG
                if (isEvenRow && !isEvenCol) color = 0;
                else if (!isEvenRow && isEvenCol) color = 2;
            } else if (cfaPattern == 2) { // GBRG
                if (!isEvenRow && isEvenCol) color = 0;
                else if (isEvenRow && !isEvenCol) color = 2;
            } else if (cfaPattern == 3) { // BGGR
                if (!isEvenRow && !isEvenCol) color = 0;
                else if (isEvenRow && isEvenCol) color = 2;
            }

            if (color == 0) { // R
                r = readRaw(y, x);
                g = (readRaw(y, x-1) + readRaw(y, x+1) + readRaw(y-1, x) + readRaw(y+1, x)) / 4.0f;
                b = (readRaw(y-1, x-1) + readRaw(y-1, x+1) + readRaw(y+1, x-1) + readRaw(y+1, x+1)) / 4.0f;
            } else if (color == 2) { // B
                b = readRaw(y, x);
                g = (readRaw(y, x-1) + readRaw(y, x+1) + readRaw(y-1, x) + readRaw(y+1, x)) / 4.0f;
                r = (readRaw(y-1, x-1) + readRaw(y-1, x+1) + readRaw(y+1, x-1) + readRaw(y+1, x+1)) / 4.0f;
            } else { // G
                g = readRaw(y, x);
                float c1 = (readRaw(y-1, x) + readRaw(y+1, x)) / 2.0f;
                float c2 = (readRaw(y, x-1) + readRaw(y, x+1)) / 2.0f;
                
                int topColor = 1;
                bool tEvenRow = ((y-1) % 2 == 0);
                if (cfaPattern == 0) {
                    if (tEvenRow && isEvenCol) topColor = 0;
                    else if (!tEvenRow && !isEvenCol) topColor = 2;
                } else if (cfaPattern == 1) {
                    if (tEvenRow && !isEvenCol) topColor = 0;
                    else if (!tEvenRow && isEvenCol) topColor = 2;
                } else if (cfaPattern == 2) {
                    if (!tEvenRow && isEvenCol) topColor = 0;
                    else if (tEvenRow && !isEvenCol) topColor = 2;
                } else if (cfaPattern == 3) {
                    if (!tEvenRow && !isEvenCol) topColor = 0;
                    else if (tEvenRow && isEvenCol) topColor = 2;
                }
                
                if (topColor == 0) { r = c1; b = c2; }
                else { b = c1; r = c2; }
            }

            // Apply White Balance Gains
            r *= rGain;
            g *= gGain;
            b *= bGain;

            // Apply Exposure Boost
            r *= exposureBoost;
            g *= exposureBoost;
            b *= exposureBoost;

            // Simple Gamma (sRGB-ish curve: x^0.45)
            // Assuming 10-bit input (0-1023), normalize to 1.0
            auto gamma = [](float v) {
                v = std::clamp(v / 1023.0f, 0.0f, 1.0f);
                return std::pow(v, 0.45f) * 255.0f;
            };

            float r8 = gamma(r);
            float g8 = gamma(g);
            float b8 = gamma(b);
            
            // Rec.601 Y = 0.299R + 0.587G + 0.114B
            float yVal = 0.299f * r8 + 0.587f * g8 + 0.114f * b8;
            yPtr[y * w + x] = static_cast<uint8_t>(std::clamp(yVal, 0.0f, 255.0f));
        }
    }

    // 2. Compute UV (Chroma) at half resolution
    for (int y = 0; y < h / 2; ++y) {
        for (int x = 0; x < w / 2; ++x) {
            int rx = x * 2;
            int ry = y * 2;
            
            int p00 = readRaw(ry, rx);
            int p01 = readRaw(ry, rx + 1);
            int p10 = readRaw(ry + 1, rx);
            int p11 = readRaw(ry + 1, rx + 1);
            
            float r = 0, g = 0, b = 0;
            if (cfaPattern == 0) { // RGGB
                r = p00; g = (p01 + p10) / 2.0f; b = p11;
            } else if (cfaPattern == 1) { // GRBG
                g = (p00 + p11) / 2.0f; r = p01; b = p10;
            } else if (cfaPattern == 2) { // GBRG
                g = (p00 + p11) / 2.0f; b = p01; r = p10;
            } else if (cfaPattern == 3) { // BGGR
                b = p00; g = (p01 + p10) / 2.0f; r = p11;
            }

            r *= rGain * exposureBoost;
            g *= gGain * exposureBoost;
            b *= bGain * exposureBoost;

            auto gamma = [](float v) {
                v = std::clamp(v / 1023.0f, 0.0f, 1.0f);
                return std::pow(v, 0.45f) * 255.0f;
            };

            float r8 = gamma(r);
            float g8 = gamma(g);
            float b8 = gamma(b);

            // Rec.601
            // U = -0.169R - 0.331G + 0.500B + 128
            // V = 0.500R - 0.419G - 0.081B + 128
            float uVal = -0.169f * r8 - 0.331f * g8 + 0.500f * b8 + 128.0f;
            float vVal = 0.500f * r8 - 0.419f * g8 - 0.081f * b8 + 128.0f;
            
            uvPtr[y * w + x * 2] = static_cast<uint8_t>(std::clamp(vVal, 0.0f, 255.0f));
            uvPtr[y * w + x * 2 + 1] = static_cast<uint8_t>(std::clamp(uVal, 0.0f, 255.0f));
        }
    }
}

void BurstPipeline::applyToneAndColor(FrameView& frame) const {
    if (!frame.data || frame.width <= 0 || frame.height <= 0) return;
    // Create a deterministic tone curve lookup table (mild S-curve)
    uint8_t lut[256];
    for (int i = 0; i < 256; ++i) {
        double v = i / 255.0;
        // Mild S-curve using smoothstep-like function: 3v^2 - 2v^3
        // Mixed with linear to make it mild and avoid crushing too much.
        double s = v * v * (3.0 - 2.0 * v);
        double finalV = (v * 0.6) + (s * 0.4);
        lut[i] = static_cast<uint8_t>(clamp01(finalV) * 255.0 + 0.5);
    }

    uint8_t* mutableData = const_cast<uint8_t*>(frame.data);
    for (int y = 0; y < frame.height; ++y) {
        uint8_t* row = mutableData + (y * frame.stride);
        for (int x = 0; x < frame.width; ++x) {
            row[x] = lut[row[x]];
        }
    }
}

void BurstPipeline::applyMildSharpening(FrameView& frame) const {
    if (!frame.data || frame.width <= 2 || frame.height <= 2) return;

    std::vector<uint8_t> temp(frame.height * frame.stride);
    uint8_t* mutableData = const_cast<uint8_t*>(frame.data);

    // Copy original data first to keep boundaries intact
    for (int y = 0; y < frame.height; ++y) {
        for (int x = 0; x < frame.width; ++x) {
            temp[y * frame.stride + x] = mutableData[y * frame.stride + x];
        }
    }

    // Mild unsharp mask (amount = 0.5)
    // kernel: [0, -1, 0; -1, 12, -1; 0, -1, 0] / 8
    for (int y = 1; y < frame.height - 1; ++y) {
        const uint8_t* rowPrev = mutableData + ((y - 1) * frame.stride);
        const uint8_t* row = mutableData + (y * frame.stride);
        const uint8_t* rowNext = mutableData + ((y + 1) * frame.stride);
        uint8_t* outRow = temp.data() + (y * frame.stride);

        for (int x = 1; x < frame.width - 1; ++x) {
            int sum = 12 * row[x] - rowPrev[x] - rowNext[x] - row[x - 1] - row[x + 1];
            outRow[x] = static_cast<uint8_t>(std::max(0, std::min(255, sum / 8)));
        }
    }

    // Copy back
    for (int y = 0; y < frame.height; ++y) {
        for (int x = 0; x < frame.width; ++x) {
            mutableData[y * frame.stride + x] = temp[y * frame.stride + x];
        }
    }
}

void BurstPipeline::applyLocalContrast(FrameView& frame) const {
    if (!frame.data || frame.width <= 4 || frame.height <= 4) return;

    int w = frame.width;
    int h = frame.height;
    int stride = frame.stride;
    uint8_t* data = const_cast<uint8_t*>(frame.data);

    // Compute Summed Area Table (SAT) for fast local mean calculation
    // SAT size is (W+1)*(H+1) to simplify boundary logic
    std::vector<uint32_t> sat((w + 1) * (h + 1), 0);
    for (int y = 0; y < h; ++y) {
        uint32_t rowSum = 0;
        const uint8_t* rowData = data + (y * stride);
        for (int x = 0; x < w; ++x) {
            rowSum += rowData[x];
            sat[(y + 1) * (w + 1) + (x + 1)] = sat[y * (w + 1) + (x + 1)] + rowSum;
        }
    }

    // Apply local contrast boost
    // Large radius (r) creates "local" contrast without looking like sharpening
    int r = std::max(10, w / 20); 
    float amount = 0.25f; // 25% boost over local mean

    for (int y = 0; y < h; ++y) {
        int y0 = std::max(0, y - r);
        int y1 = std::min(h, y + r + 1);
        uint8_t* rowData = data + (y * stride);

        for (int x = 0; x < w; ++x) {
            int x0 = std::max(0, x - r);
            int x1 = std::min(w, x + r + 1);

            uint32_t sum = sat[y1 * (w + 1) + x1] - sat[y0 * (w + 1) + x1] - sat[y1 * (w + 1) + x0] + sat[y0 * (w + 1) + x0];
            int count = (y1 - y0) * (x1 - x0);
            float localMean = static_cast<float>(sum) / count;

            float val = static_cast<float>(rowData[x]);
            // Result = val + amount * (val - localMean)
            // This pushes values away from the local mean, effectively increasing local contrast.
            float result = val + amount * (val - localMean);
            rowData[x] = static_cast<uint8_t>(std::max(0.0f, std::min(255.0f, result + 0.5f)));
        }
    }
}

bool BurstPipeline::saveDebugPgm(const FrameView& frame, const std::string& filepath) const {
    if (!frame.data || frame.width == 0 || frame.height == 0) return false;

    std::ofstream ofs(filepath, std::ios::binary);
    if (!ofs) return false;

    ofs << "P5\n" << frame.width << " " << frame.height << "\n255\n";
    for (int y = 0; y < frame.height; ++y) {
        ofs.write(reinterpret_cast<const char*>(frame.data + y * frame.stride), frame.width);
    }
    return ofs.good();
}

std::string BurstPipeline::describe() const {
    std::ostringstream oss;
    oss << "BurstPipeline(v0.2 starter; deterministic scoring, basic translation align, robust average merge, tone curve, PGM export)";
    return oss.str();
}

} // namespace smartcam

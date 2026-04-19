# Testing and Evaluation

## 1. Evaluation principle

Do not trust "looks good on one phone in one room."
This project requires repeatable quality checks.

## 2. Core evaluation scenes

### Scene set A — indoor people
- living room lamp light
- mixed warm/cool lighting
- seated subject
- slight motion and expression changes

### Scene set B — children / pets
- indoor motion
- moderate low light
- quick gestures / movement

### Scene set C — backlit portrait
- person near bright window
- face detail retention
- highlight clipping check

### Scene set D — night street
- point lights
- shadows
- motion risk
- highlight rolloff

### Scene set E — documents / objects
- fine detail
- edge preservation
- noise / sharpening inspection

### Scene set F — moderate zoom
- park sign / building detail / distant subject
- 1.5x to 3x crop path evaluation

## 3. Metrics to log

### Performance
- capture latency
- processing time total
- time per stage
- memory use estimate
- device thermals if possible

### Quality proxies
- frame sharpness score
- alignment confidence
- merge rejection ratio
- highlight clip estimate
- output histogram summary

### Human review
- face naturalness
- shadow cleanliness
- highlight handling
- motion artifact severity
- overprocessing severity
- "would I keep this shot?" yes/no

## 4. Comparison baselines
Compare against:
- device stock camera default mode
- a simple third-party app
- the app's own single-frame fallback

## 5. Dev-build debug outputs
Allow optional save of:
- source burst frames
- chosen reference frame
- alignment vectors or overlays
- confidence masks
- merge intermediate
- final before/after finishing
- timing report JSON

## 6. Evaluation discipline
A change is not a win unless it improves at least one of:
- image quality
- output consistency
- runtime feasibility
- user-visible reliability

without meaningfully worsening another critical category.

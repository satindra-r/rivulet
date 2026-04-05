#ifdef GL_ES
precision mediump float;
#endif

uniform vec2 resolution;
uniform vec2 points[50];
uniform float radii[50];
uniform int count;
uniform float blur;

float smoothMin(float a, float b, float blur){
    if (blur == 0){
        return min(a, b);
    }
    return -log(exp(-a / blur) + exp(-b / blur)) * blur;
}

// https://iquilezles.org/articles/distfunctions2d/
float sdUnevenCapsule(vec2 p, vec2 p1, vec2 p2, float r1, float r2){
    vec2  p2p1 = p2 - p1;
    float h = length(p2p1);
    vec2  pll = p2p1 / h;
    vec2  perp  = vec2(-pll.y, pll.x);

    vec2  pp1    = p - p1;

    vec2 pScaled = vec2(abs(dot(pp1, perp)), dot(pp1, pll));

    float b = (r1 - r2) / h;
    float a  = sqrt(1.0 - b*b);

    float k = dot(pScaled, vec2(-b, a));

    if (k < 0.0) return length(pScaled) - r1;
    if (k > a*h) return length(pScaled-vec2(0.0, h)) - r2;
    return dot(pScaled, vec2(a, b)) - r1;
}

void main() {
    float aspect = resolution.x / resolution.y;
    vec2 uv = gl_FragCoord.xy / resolution.xy;
    uv.x *= aspect;

    float x = uv.x;
    float y = uv.y;

    float scaledSize = 1e20;

    /*for (int i = 0; i < count; i++) {

        vec2 p = points[i];
        p.x *= aspect;

        float dx = p.x - x;
        float dy = p.y - y;
        float dist = sqrt(dx * dx + dy * dy) - radii[i];

        scaledSize = smoothMin(scaledSize, dist, blur);
    }*/

    for (int i = 0; i < count - 1; i++) {


        float r1 = radii[i];
        float r2 = radii[i + 1];

        vec2 p1 = points[i];     p1.x *= aspect;
        vec2 p2 = points[i + 1]; p2.x *= aspect;

        float dist = sdUnevenCapsule(vec2(x, y), p1, p2, r1, r2);
        scaledSize = smoothMin(scaledSize, dist, blur);

        /*       float x1 = p1.x;
                float y1 = p1.y;
                float x2 = p2.x;
                float y2 = p2.y;

                float dists[2];
                dists[0] = 0.0; dists[1] = 0.0;
                int valid[2];
                valid[0] = 0; valid[1] = 0;

                float signs[2];
                signs[0] = -1.0;
                signs[1] =  1.0;

                float distanceVal = sqrt(pow(x2 - x1, 2.0) + pow(y2 - y1, 2.0));

                if (r1 - r2 < distanceVal) {
                    for (int j = 0; j < 2; j++) {
                        float angle = signs[j] * acos((r1 - r2) / distanceVal) + atan(y2 - y1, x2 - x1);

                        float cosA = cos(angle);
                        float sinA = sin(angle);

                        float dist = cosA * (x - x1) + sinA * (y - y1) - r1;
                        dists[j] = dist;

                        vec2 pf  = vec2(x  - cosA * dist, y  - sinA * dist);
                        vec2 pr1 = vec2(x1 + r1 * cosA,   y1 + r1 * sinA);
                        vec2 pr2 = vec2(x2 + r2 * cosA,   y2 + r2 * sinA);

                        if (dot(pf - pr1, pr2 - pf) >= 0.0) {
                            valid[j] = 2;
                        } else if (dot(pr1 - pf, pr2 - pr1) >= 0.0) {
                            if (r1 <= r2) {
                                valid[j] = 1;
                            }
                        } else if (dot(pr2 - pf, pr1 - pr2) >= 0.0) {
                            if (r2 <= r1) {
                                valid[j] = 1;
                            }
                        }
                    }
                    float totalDist = 1e20;
                    if (dists[0] <= 0.0 && dists[1] <= 0.0) {
                        if (valid[0] == 2 && valid[1] == 2) {
                            totalDist = max(dists[0], dists[1]);
                        } else {
                            if (valid[0] == 2 && valid[1] == 1) {
                                totalDist = dists[0];
                            }
                            if (valid[1] == 2 && valid[0] == 1) {
                                totalDist = dists[1];
                            }
                        }
                    }
                    if (dists[0] > 0.0 && valid[0] == 2) {
                        if (dists[0] < totalDist) totalDist = dists[0];
                    }
                    if (dists[1] > 0.0 && valid[1] == 2) {
                        if (dists[1] < totalDist) totalDist = dists[1];
                    }
                    scaledSize = smoothMin(scaledSize, totalDist, blur);
                }*/
    }
    vec3 col = vec3(0.569, 0.800, 0.941);
    vec3 bg = vec3(0.392, 0.611, 0.561);
    float mask = smoothstep(0.005, 0.0, scaledSize - blur);
    gl_FragColor = vec4(col*mask + bg*(1 - mask), 1.0);
}

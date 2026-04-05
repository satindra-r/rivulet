import processing.core.PApplet;
import processing.core.PVector;
import processing.event.MouseEvent;
import processing.opengl.PShader;

import java.awt.*;
import java.io.File;
import java.util.Arrays;

public class Rivulet extends PApplet {
	int len = 50;
	PVector[] skeleton = new PVector[len];
	float[] boneLength = new float[len];
	float[] elasticity = new float[len];
	float[] boneWiggle = new float[len];
	float[] size = new float[len];

	int width = Toolkit.getDefaultToolkit().getScreenSize().width;
	int height = Toolkit.getDefaultToolkit().getScreenSize().height;
	int ctr = 0;
	float blur = 0;
	final float[] sign = new float[]{1, -1};
	final boolean hardwareAcceleration = true;
	final float[] angles = new float[]{(float) (2 * Math.PI / 6), (float) (3 * Math.PI / 6), (float) (4 * Math.PI / 6), -(float) (2 * Math.PI / 6), -(float) (3 * Math.PI / 6), -(float) (4 * Math.PI / 6)};
	PShader circleShader;


	public static void main(String[] args) {
		PApplet.main("Rivulet");
	}

	@Override
	public void settings() {
		size(width, height, P2D);
	}

	@Override
	public void setup() {
		File f = new File(sketchPath("data/shader.glsl"));
		circleShader = loadShader(f.getAbsolutePath());
		colorMode(HSB, 360, 1, 1);
		background(0);
		for (int i = 0; i < len; i++) {
			skeleton[i] = new PVector(10, 0);
		}

		Arrays.fill(boneLength, 10);
		boneLength[0] = 50;
		for (int i = 0; i < len; i++) {
			elasticity[i] = 0.75f + (0.0025f * i);
		}

		Arrays.fill(boneWiggle, (float) (3 * Math.PI / 16));

		for (int i = 0; i < len; i++) {
			size[i] = 50 - (0.75f * i);
		}
	}

	@Override
	public void draw() {
		skeleton[0] = new PVector(mouseX, mouseY);

		PVector prevBone = PVector.sub(skeleton[0], skeleton[1]);
		for (int i = 1; i < len; i++) {
			if (i > 1) {
				PVector bone = PVector.sub(skeleton[i - 1], skeleton[i]);
				float wiggle = PVector.angleBetween(bone, prevBone);

				if (wiggle > boneWiggle[i - 1]) {
					PVector boneP = bone.copy();
					PVector boneN = bone.copy();
					boneP.rotate(wiggle - boneWiggle[i - 1]).setMag(bone.mag());
					boneN.rotate(-wiggle + boneWiggle[i - 1]).setMag(bone.mag());

					if (PVector.angleBetween(boneP, prevBone) < PVector.angleBetween(boneN, prevBone)) {
						skeleton[i].set(PVector.sub(skeleton[i - 1], boneP));
						prevBone = boneP;
					} else {
						skeleton[i].set(PVector.sub(skeleton[i - 1], boneN));
						prevBone = boneN;
					}
				} else {
					prevBone = bone;
				}
			}

			PVector delta = PVector.sub(skeleton[i - 1], skeleton[i]);
			if (delta.mag() > boneLength[i - 1]) {
				skeleton[i].add(delta.setMag(elasticity[i - 1] * (delta.mag() - boneLength[i - 1])));
			}
		}

		if (hardwareAcceleration) {
			float[] posArray = new float[(len - 1) * 2];
			float[] radiiArray = new float[len - 1];
			for (int i = 0; i < len - 1; i++) {
				posArray[i * 2] = skeleton[i + 1].x / width;
				posArray[i * 2 + 1] = 1.0f - (skeleton[i + 1].y / height);

				radiiArray[i] = (size[i + 1] / width);
			}
			circleShader.set("resolution", (float) width, (float) height);
			circleShader.set("points", posArray, 2);
			circleShader.set("radii", radiiArray);
			circleShader.set("count", skeleton.length - 1);
			circleShader.set("blur", blur);


			shader(circleShader);
			rect(0, 0, width, height);
			resetShader();
		} else {
			loadPixels();
			for (int i = 0; i < height; i++) {
				for (int j = 0; j < width; j++) {
					if (sdf(j, i, skeleton, size) < blur) {
						pixels[i * width + j] = color(180, 1, 1);
					}
				}
			}
			updatePixels();
		}

		noStroke();

		fill(0, 0.25f, 0.06f);

		circle(skeleton[0].x, skeleton[0].y, size[0]);

		strokeWeight(5);
		stroke(209, 0.97f, 1);
		PVector bone0 = PVector.sub(skeleton[0], skeleton[1]).normalize();
		PVector normal0 = bone0.copy().rotate((float) Math.PI / 2);
		PVector energy = normal0.copy().setMag(size[0] / 2);
		PVector hand = normal0.copy().setMag(size[1] / 2);
		PVector eye = bone0.copy().setMag(size[1] / 4);

		line(skeleton[0].x - energy.x, skeleton[0].y - energy.y, skeleton[0].x + energy.x, skeleton[0].y + energy.y);

		stroke(203, 0.40f, 0.93f);
		line(skeleton[1].x + hand.x, skeleton[1].y + hand.y, skeleton[0].x + energy.x, skeleton[0].y + energy.y);
		line(skeleton[1].x - hand.x, skeleton[1].y - hand.y, skeleton[0].x - energy.x, skeleton[0].y - energy.y);

		strokeWeight(3);
		stroke(282, 1, 0.79f);
		for (float angle : angles) {
			PVector gillsStart = bone0.copy().rotate(angle).setMag(5 * size[1] / 8);
			PVector gillsEnd = gillsStart.copy().setMag(size[1]);

			line(skeleton[1].x + gillsStart.x, skeleton[1].y + gillsStart.y, skeleton[1].x + gillsEnd.x, skeleton[1].y + gillsEnd.y);

		}


		noStroke();

		fill(282, 1, 0.79f);
		circle(skeleton[1].x + eye.x + hand.x / 2, skeleton[1].y + eye.y + hand.y / 2, size[1] / 3);
		circle(skeleton[1].x + eye.x - hand.x / 2, skeleton[1].y + eye.y - hand.y / 2, size[1] / 3);

		fill(0, 0, 0);
		circle(skeleton[1].x + eye.x + hand.x / 2, skeleton[1].y + eye.y + hand.y / 2, size[1] / 5);
		circle(skeleton[1].x + eye.x - hand.x / 2, skeleton[1].y + eye.y - hand.y / 2, size[1] / 5);

		triangle(skeleton[1].x + eye.x / 3, skeleton[1].y + eye.y / 3,
				skeleton[1].x + 2 * eye.x / 3 + hand.x / 5, skeleton[1].y + 2 * eye.y / 3 + hand.y / 5,
				skeleton[1].x + 2 * eye.x / 3 - hand.x / 5, skeleton[1].y + 2 * eye.y / 3 - hand.y / 5);

/*		for (int i = len - 1; i > -1; i--) {
			fill(240, 1, 1);
			circle(skeleton[i].x, skeleton[i].y, 5);
		}*/
	}

	@Override
	public void mouseWheel(MouseEvent event) {
		ctr += event.getCount();
		blur = Math.abs(ctr) / 1000.0f;
	}

	float sdf(int x, int y, PVector[] skeleton, float[] size) {
		float scaledSize = Integer.MAX_VALUE;
		for (int i = 0; i < skeleton.length; i++) {
			float dist = skeleton[i].dist(new PVector(x, y)) - size[i];
			scaledSize = Math.min(scaledSize, dist);
		}
		for (int i = 0; i < skeleton.length - 1; i++) {
			float r1 = size[i];
			float r2 = size[i + 1];

			float x1 = skeleton[i].x;
			float y1 = skeleton[i].y;
			float x2 = skeleton[i + 1].x;
			float y2 = skeleton[i + 1].y;

			float[] dists = new float[]{0, 0};
			int[] valid = new int[]{0, 0};

			for (int j = 0; j < 2; j++) {
				float distance = (float) Math.hypot((x2 - x1), (y2 - y1));
				if (r1 - r2 < distance) {
					double angle = sign[j] * Math.acos((r1 - r2) / distance) + Math.atan2(y2 - y1, x2 - x1);
					float dist = (float) (Math.cos(angle) * (x - x1) + Math.sin(angle) * (y - y1) - r1);

					PVector pf = new PVector((float) (x - Math.cos(angle) * dist), (float) (y - Math.sin(angle) * dist));

					PVector pr1 = new PVector((float) (x1 + r1 * Math.cos(angle)), (float) (y1 + r1 * Math.sin(angle)));
					PVector pr2 = new PVector((float) (x2 + r2 * Math.cos(angle)), (float) (y2 + r2 * Math.sin(angle)));

					if (PVector.dot(PVector.sub(pf, pr1), PVector.sub(pr2, pf)) >= 0) {
						valid[j] = 2;
					} else if (PVector.dot(PVector.sub(pr1, pf), PVector.sub(pr2, pr1)) >= 0) {
						if (r1 <= r2) {
							valid[j] = 1;
						}
					} else if (PVector.dot(PVector.sub(pr2, pf), PVector.sub(pr1, pr2)) >= 0) {
						if (r2 <= r1) {
							valid[j] = 1;
						}
					}
					dists[j] = dist;
				}
			}

			if (dists[0] <= 0 && dists[1] <= 0) {
				if (valid[0] == 2 && valid[1] == 2) {
					scaledSize = min(scaledSize, Math.max(dists[0], dists[1]));
				} else {
					if (valid[0] == 2 && valid[1] == 1) {
						scaledSize = min(scaledSize, dists[0]);
					}
					if (valid[1] == 2 && valid[0] == 1) {
						scaledSize = min(scaledSize, dists[1]);
					}

				}
			}
			if (dists[0] >= 0 && valid[0] == 2) {
				scaledSize = min(scaledSize, dists[0]);
			}
			if (dists[1] >= 0 && valid[1] == 2) {
				scaledSize = min(scaledSize, dists[1]);
			}


		}
		return scaledSize;
	}
}
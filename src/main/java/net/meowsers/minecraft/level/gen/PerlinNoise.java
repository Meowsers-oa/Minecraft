package net.meowsers.minecraft.level.gen;

import java.util.Random;

// I've mostly just copied this from wherever I've found online and then
// just adjusted it to my needs. I'm too stupid to understand this
public class PerlinNoise {
	private final int[] permutation = new int[512];
	private final double[] frequencies;
	private final double[] amplitudes;

	public PerlinNoise(long seed, double scale, int octaves) {
		if (scale <= 0 || octaves < 1)
			throw new IllegalArgumentException("Expected positive scale and octaves");

		Random random = new Random(seed);
		for (int i = 0; i < 256; i++) permutation[i] = i;
		for (int i = 255; i > 0; i--) {
			int j = random.nextInt(i + 1);
			int temp = permutation[i];
			permutation[i] = permutation[j];
			permutation[j] = temp;
		}
		System.arraycopy(permutation, 0, permutation, 256, 256);

		frequencies = new double[octaves];
		amplitudes = new double[octaves];
		double frequency = 1f / scale;
		double amplitude = 1f;
		double total = 0f;
		for (int i = 0; i < octaves; i++) {
			frequencies[i] = frequency;
			amplitudes[i] = amplitude;
			total += amplitude;
			frequency *= 2f;
			amplitude *= 0.5f;
		}
		for (int i = 0; i < octaves; i++) amplitudes[i] /= total;
	}

	public double sample(double x, double z) {
		return sample(x, 0, z);
	}

	public double sample(double x, double y, double z) {
		double value = 0f;
		for (int i = 0; i < frequencies.length; i++) {
			double f = frequencies[i];
			value += noise(x * f, y * f, z * f) * amplitudes[i];
		}
		return value;
	}

	private double noise(double x, double y, double z) {
		int cellX = (int) Math.floor(x);
		int cellY = (int) Math.floor(y);
		int cellZ = (int) Math.floor(z);
		x -= cellX;
		y -= cellY;
		z -= cellZ;

		// Look up the eight corners of the cell containing this point.
		int a = permutation[cellX & 255] + (cellY & 255);
		int b = permutation[(cellX & 255) + 1] + (cellY & 255);
		int aa = permutation[a] + (cellZ & 255);
		int ab = permutation[a + 1] + (cellZ & 255);
		int ba = permutation[b] + (cellZ & 255);
		int bb = permutation[b + 1] + (cellZ & 255);

		double u = fade(x);
		double v = fade(y);
		double w = fade(z);
		double near = lerp(v, lerp(u, gradient(aa, x, y, z), gradient(ba, x - 1, y, z)), lerp(u, gradient(ab, x, y - 1, z), gradient(bb, x - 1, y - 1, z)));
		double far = lerp(v, lerp(u, gradient(aa + 1, x, y, z - 1), gradient(ba + 1, x - 1, y, z - 1)), lerp(u, gradient(ab + 1, x, y - 1, z - 1), gradient(bb + 1, x - 1, y - 1, z - 1)));
		return lerp(w, near, far);
	}

	private double gradient(int index, double x, double y, double z) {
		int hash = permutation[index] & 15;
		double u = hash < 8 ? x : y;
		double v = hash < 4 ? y : (hash == 12 || hash == 14 ? x : z);
		return ((hash & 1) == 0 ? u : -u) + ((hash & 2) == 0 ? v : -v);
	}

	private static double fade(double t) {
		return t * t * t * (t * (t * 6 - 15) + 10);
	}

	private static double lerp(double t, double a, double b) {
		return a + t * (b - a);
	}
}

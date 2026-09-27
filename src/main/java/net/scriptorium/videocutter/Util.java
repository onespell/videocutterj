package net.scriptorium.videocutter;

import net.scriptorium.videocutter.util.FileUtil;
import org.apache.commons.lang3.StringUtils;
import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.javacv.FFmpegLogCallback;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.bytedeco.ffmpeg.global.avutil.AV_LOG_WARNING;
import static org.bytedeco.ffmpeg.global.avutil.setLogCallback;

public class Util {

	public static void init() {
		final Path confPath = getConfPath();
		final Path log4j = confPath.resolve("log4j2.xml");
		if (Files.isRegularFile(log4j)) {
			System.setProperty("log4j2.configurationFile", log4j.toUri().toString());
		}
		Settings.load(confPath);
		ensureFfmpegLogging();
	}

	/**
	 * Retained to prevent GC of the native callback trampoline.
	 */
	private static final FFmpegLogCallback FFMPEG_LOG_CALLBACK = new FFmpegLogCallback() {
		@Override
		public void call(final int level, final BytePointer message) {
			final String msg = message == null || message.isNull() ? "" : message.getString();
			if (msg.contains("Discarding excessive bitstream in packed xvid")) {
				return; // suppress this noisy mpeg4 decoder warning
			}
			super.call(level, message);
		}
	};

	/**
	 * Suppress noisy JavaCV/FFmpeg info logs (e.g. rejected demuxer options for pixel_format).
	 */
	private static void ensureFfmpegLogging() {
		FFmpegLogCallback.setLevel(AV_LOG_WARNING);
		setLogCallback(FFMPEG_LOG_CALLBACK);
	}

	public static Path getConfPath() {
		final Path appDir = FileUtil.getPath(Videocutter.class).getParent();
		return appDir.resolve("conf");
	}

	public static Path getPathArgument(final String[] args) {
		String s = null;
		for (final String arg : args) {
			if (!arg.startsWith("-")) {
				s = arg;
			}
		}
		return StringUtils.isBlank(s) ? null : Path.of(s).toAbsolutePath();
	}

	public static String formatFileSize(final long v) {
		if (v < 1024) {
			return v + " B";
		}
		final int z = (63 - Long.numberOfLeadingZeros(v)) / 10;
		return String.format("%.1f %sB", (double) v / (1L << (z * 10)), " KMGTPE".charAt(z));
	}
}

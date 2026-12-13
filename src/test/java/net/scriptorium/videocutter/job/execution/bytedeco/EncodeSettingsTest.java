package net.scriptorium.videocutter.job.execution.bytedeco;

import org.junit.Test;

import static org.bytedeco.ffmpeg.global.avcodec.AV_CODEC_ID_AAC;
import static org.bytedeco.ffmpeg.global.avcodec.AV_CODEC_ID_AC3;
import static org.bytedeco.ffmpeg.global.avcodec.AV_CODEC_ID_DTS;
import static org.bytedeco.ffmpeg.global.avcodec.AV_CODEC_ID_OPUS;
import static org.bytedeco.ffmpeg.global.avcodec.AV_CODEC_ID_VORBIS;
import static org.bytedeco.ffmpeg.global.avcodec.AV_CODEC_ID_WMAV2;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EncodeSettingsTest {

	@Test
	public void stereoBitrateIsFloored() {
		assertEquals(160_000, EncodeSettings.audioBitrate(448_000, 2));
	}

	@Test
	public void surroundBitrateScalesWithChannels() {
		assertEquals(384_000, EncodeSettings.audioBitrate(448_000, 6));
		assertEquals(448_000, EncodeSettings.audioBitrate(0, 7));
	}

	@Test
	public void bitrateIsCapped() {
		assertEquals(512_000, EncodeSettings.audioBitrate(1_500_000, 8));
	}

	@Test
	public void lowSourceBitrateIsNotBelowFloor() {
		assertEquals(160_000, EncodeSettings.audioBitrate(96_000, 2));
	}

	@Test
	public void unknownSourceBitrateUsesChannelTarget() {
		assertEquals(160_000, EncodeSettings.audioBitrate(0, 1));
		assertEquals(384_000, EncodeSettings.audioBitrate(0, 6));
	}

	@Test
	public void matroskaCopiesAnyAudioCodec() {
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_AC3, "MKV"));
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_DTS, "mkv"));
	}

	@Test
	public void aviCopiesOnlyWidelySupportedAudioCodecs() {
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_AC3, "AVI"));
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_AAC, "AVI"));
		assertFalse(EncodeSettings.canCopyAudio(AV_CODEC_ID_OPUS, "AVI"));
		assertFalse(EncodeSettings.canCopyAudio(AV_CODEC_ID_AC3, "UNKNOWN"));
	}

	@Test
	public void mp4CopiesOnlySupportedAudioCodecs() {
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_AC3, "MP4"));
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_AAC, "HEVC"));
		assertFalse(EncodeSettings.canCopyAudio(AV_CODEC_ID_DTS, "MP4"));
	}

	@Test
	public void webmAndWmvRestrictAudioCodecs() {
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_OPUS, "WEBM"));
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_VORBIS, "WEBM"));
		assertFalse(EncodeSettings.canCopyAudio(AV_CODEC_ID_AAC, "WEBM"));
		assertTrue(EncodeSettings.canCopyAudio(AV_CODEC_ID_WMAV2, "WMV"));
		assertFalse(EncodeSettings.canCopyAudio(AV_CODEC_ID_AC3, "WMV"));
	}
}

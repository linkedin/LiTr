/*
 * Copyright 2019 LinkedIn Corporation
 * All Rights Reserved.
 *
 * Licensed under the BSD 2-Clause License (the "License").  See License in the project root for
 * license information.
 */
package com.linkedin.android.litr;

import android.media.MediaFormat;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.linkedin.android.litr.codec.Decoder;
import com.linkedin.android.litr.codec.Encoder;
import com.linkedin.android.litr.io.MediaSource;
import com.linkedin.android.litr.io.MediaTarget;
import com.linkedin.android.litr.render.Renderer;

/**
 * Transformation instruction for a specific track. Must be constructed using a {@link Builder}.
 */
public class TrackTransform {
    private final MediaSource mediaSource;
    private final Decoder decoder;
    private final Renderer renderer;
    private final Encoder encoder;
    private final MediaTarget mediaTarget;

    private final MediaFormat targetFormat;
    private final int sourceTrack;
    private final int targetTrack;
    private final boolean drainEncoderBeforeRender;

    private TrackTransform(@NonNull MediaSource mediaSource,
                           @Nullable Decoder decoder,
                           @Nullable Renderer renderer,
                           @Nullable Encoder encoder,
                           @NonNull MediaTarget mediaTarget,
                           @Nullable MediaFormat targetFormat,
                           int sourceTrack,
                           int targetTrack,
                           boolean drainEncoderBeforeRender) {
        this.mediaSource = mediaSource;
        this.decoder = decoder;
        this.renderer = renderer;
        this.encoder = encoder;
        this.mediaTarget = mediaTarget;
        this.targetFormat = targetFormat;
        this.sourceTrack = sourceTrack;
        this.targetTrack = targetTrack;
        this.drainEncoderBeforeRender = drainEncoderBeforeRender;
    }

    /**
     * Get {@link MediaSource}
     * @return {@link MediaSource} for a track
     */
    @NonNull
    public MediaSource getMediaSource() {
        return mediaSource;
    }

    /**
     * Get {@link Decoder}
     * @return {@link Decoder} for a track, null if none
     */
    @Nullable
    public Decoder getDecoder() {
        return decoder;
    }

    /**
     * Get {@link Renderer} for a track
     * @return {@link Renderer} for a track, null if none
     */
    @Nullable
    public Renderer getRenderer() {
        return renderer;
    }

    /**
     * Get {@link Encoder} for a track
     * @return {@link Encoder} for a track, null if none
     */
    @Nullable
    public Encoder getEncoder() {
        return encoder;
    }

    /**
     * get {@link MediaTarget} for a track
     * @return {@link MediaTarget} for a track
     */
    @NonNull
    public MediaTarget getMediaTarget() {
        return mediaTarget;
    }

    /**
     * Get target {@link MediaFormat} for a track
     * @return target format, null if none
     */
    @Nullable
    public MediaFormat getTargetFormat() {
        return targetFormat;
    }

    /**
     * Track index of a source track in {@link MediaSource}
     * @return source track index
     */
    public int getSourceTrack() {
        return sourceTrack;
    }

    /**
     * Track index of a target track in {@link MediaTarget}
     * @return target track index
     */
    public int getTargetTrack() {
        return targetTrack;
    }

    /**
     * Whether a video track drains its encoder's ready output before each render.
     * See {@link Builder#setDrainEncoderBeforeRender(boolean)}.
     * @return true if the encoder is drained before each render, false (the default) otherwise
     */
    public boolean shouldDrainEncoderBeforeRender() {
        return drainEncoderBeforeRender;
    }

    public static class Builder {

        private final MediaSource mediaSource;
        private final int sourceTrack;
        private final MediaTarget mediaTarget;

        private Decoder decoder;
        private Renderer renderer;
        private Encoder encoder;
        private MediaFormat targetFormat;
        private int targetTrack;
        private boolean drainEncoderBeforeRender;

        public Builder(@NonNull MediaSource mediaSource,
                       int sourceTrack,
                       @NonNull MediaTarget mediaTarget) {
            this.mediaSource = mediaSource;
            this.sourceTrack = sourceTrack;
            this.mediaTarget = mediaTarget;

            // unless specified, target track defaults to source track
            this.targetTrack = sourceTrack;
        }

        @NonNull
        public Builder setDecoder(@Nullable Decoder decoder) {
            this.decoder = decoder;
            return this;
        }

        @NonNull
        public Builder setRenderer(@Nullable Renderer renderer) {
            this.renderer = renderer;
            return this;
        }

        @NonNull
        public Builder setEncoder(@Nullable Encoder encoder) {
            this.encoder = encoder;
            return this;
        }

        @NonNull
        public Builder setTargetFormat(@Nullable MediaFormat targetFormat) {
            this.targetFormat = targetFormat;
            return this;
        }

        @NonNull
        public Builder setTargetTrack(int targetTrack) {
            this.targetTrack = targetTrack;
            return this;
        }

        /**
         * Make a video track take every encoded frame its encoder has ready, and write it to the target, right before
         * each decoded frame is rendered into the encoder's input surface. By default, a video track renders a frame
         * first and then takes at most one encoded frame. On some devices, an encoder whose output is not drained can
         * stop taking frames from its input surface, and the render then blocks the thread that would drain it.
         * Ignored for tracks that are not video. Defaults to false.
         * @param drainEncoderBeforeRender true to drain the encoder's ready output before each render
         */
        @NonNull
        public Builder setDrainEncoderBeforeRender(boolean drainEncoderBeforeRender) {
            this.drainEncoderBeforeRender = drainEncoderBeforeRender;
            return this;
        }

        @NonNull
        public TrackTransform build() {
            return new TrackTransform(mediaSource,
                                      decoder,
                                      renderer,
                                      encoder,
                                      mediaTarget,
                                      targetFormat,
                                      sourceTrack,
                                      targetTrack,
                                      drainEncoderBeforeRender);
        }
    }
}

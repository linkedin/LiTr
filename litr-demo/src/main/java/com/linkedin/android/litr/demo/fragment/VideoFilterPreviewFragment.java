/*
 * Copyright 2019 LinkedIn Corporation
 * All Rights Reserved.
 *
 * Licensed under the BSD 2-Clause License (the "License").  See License in the project root for
 * license information.
 */
package com.linkedin.android.litr.demo.fragment;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.VideoSize;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import com.linkedin.android.litr.demo.BaseTransformationFragment;
import com.linkedin.android.litr.demo.MediaPickerListener;
import com.linkedin.android.litr.demo.data.SourceMedia;
import com.linkedin.android.litr.demo.databinding.FragmentVideoFilterPreviewBinding;
import com.linkedin.android.litr.filter.GlFrameRenderFilter;
import com.linkedin.android.litr.preview.VideoPreviewRenderer;

// AspectRatioFrameLayout is an unstable media3 API
@OptIn(markerClass = UnstableApi.class)
public class VideoFilterPreviewFragment extends BaseTransformationFragment implements MediaPickerListener {

    private FragmentVideoFilterPreviewBinding binding;

    private ArrayAdapter<DemoFilter> adapter;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExoPlayer exoPlayer;

    private VideoPreviewRenderer renderer;

    private final Player.Listener playerListener = new Player.Listener() {
        @Override
        public void onVideoSizeChanged(@NonNull VideoSize videoSize) {
            if (binding != null && videoSize.height > 0) {
                binding.videoFrame.setAspectRatio((float) videoSize.width / videoSize.height);
            }
        }
    };

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, DemoFilter.values());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        Context context = getContext().getApplicationContext();
        exoPlayer = new ExoPlayer.Builder(context).build();
        // The renderer creates its surface texture on the GL thread, but ExoPlayer must be accessed from the main thread
        renderer = new VideoPreviewRenderer(surfaceTexture ->
                mainHandler.post(() -> exoPlayer.setVideoSurface(new Surface(surfaceTexture))));
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentVideoFilterPreviewBinding.inflate(inflater, container, false);

        SourceMedia sourceMedia = new SourceMedia();
        binding.setSourceMedia(sourceMedia);

        binding.sectionPickVideo.buttonPickVideo.setOnClickListener(view -> pickVideo(VideoFilterPreviewFragment.this));

        binding.spinnerFilters.setAdapter(adapter);
        binding.spinnerFilters.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                renderer.setFilter((GlFrameRenderFilter) adapter.getItem(position).filter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        exoPlayer.setVideoSurfaceView(binding.videoPreview);
        exoPlayer.setRepeatMode(Player.REPEAT_MODE_ALL);
        exoPlayer.addListener(playerListener);

        binding.videoPreview.setRenderer(renderer);

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        exoPlayer.setPlayWhenReady(true);
    }

    @Override
    public void onPause() {
        super.onPause();
        exoPlayer.setPlayWhenReady(false);
    }

    @Override
    public void onDetach() {
        super.onDetach();

        mainHandler.removeCallbacksAndMessages(null);
        exoPlayer.removeListener(playerListener);
        renderer.release();
        exoPlayer.release();
    }

    @Override
    public void onMediaPicked(@NonNull Uri uri) {
        SourceMedia sourceMedia = binding.getSourceMedia();
        updateSourceMedia(sourceMedia, uri);

        exoPlayer.setMediaItem(MediaItem.fromUri(uri));
        exoPlayer.prepare();
        exoPlayer.setPlayWhenReady(true);
    }
}

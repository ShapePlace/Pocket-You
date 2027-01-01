/*
 * Catroid, Copyright (C) 2010-2025 The Catrobat Team. GNU AGPL v3 or later.
 * Changed for Pocket You: grid of shaped cards with names and an empty state.
 */
package org.catrobat.catroid.ui.recyclerview.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.catrobat.catroid.R;
import org.catrobat.catroid.common.ProjectData;
import org.catrobat.catroid.io.ProjectAndSceneScreenshotLoader;
import org.catrobat.catroid.ui.PocketShapeImageView;
import org.catrobat.catroid.ui.recyclerview.ProjectListener;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class HorizontalProjectsAdapter extends RecyclerView.Adapter<HorizontalProjectsAdapter.ViewHolder> {

	private static final int THUMBNAIL_SIZE = 300;
	private static final int MAX_CARDS = 6;
	private static final int TYPE_PROJECT = 0;
	private static final int TYPE_EMPTY = 1;

	private List<ProjectData> items;
	private boolean loaded;
	private final ProjectListener listener;

	public HorizontalProjectsAdapter(ProjectListener listener) {
		this.listener = listener;
	}

	public void setItems(List<ProjectData> items) {
		this.items = items;
		loaded = true;
		notifyDataSetChanged();
	}

	private boolean isEmpty() {
		return items == null || items.isEmpty();
	}

	@Override
	public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
		super.onAttachedToRecyclerView(recyclerView);
		if (recyclerView.getLayoutManager() instanceof GridLayoutManager) {
			final GridLayoutManager grid = (GridLayoutManager) recyclerView.getLayoutManager();
			grid.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
				@Override
				public int getSpanSize(int position) {
					return isEmpty() ? grid.getSpanCount() : 1;
				}
			});
		}
	}

	@Override
	public int getItemViewType(int position) {
		return isEmpty() ? TYPE_EMPTY : TYPE_PROJECT;
	}

	@NonNull
	@Override
	public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		int layout = viewType == TYPE_EMPTY ? R.layout.pocket_recent_empty : R.layout.pocket_project_item;
		return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
	}

	@Override
	public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
		if (holder.image == null) {
			return;
		}
		ProjectData project = items.get(position);
		holder.image.setShape(position);
		holder.name.setText(project.getName());

		ProjectAndSceneScreenshotLoader loader =
				new ProjectAndSceneScreenshotLoader(THUMBNAIL_SIZE, THUMBNAIL_SIZE);
		loader.loadAndShowScreenshot(project.getName(),
				loader.getScreenshotSceneName(project.getDirectory()), false,
				holder.image);
	}

	@Override
	public int getItemCount() {
		if (!loaded) {
			return 0;
		}
		return isEmpty() ? 1 : Math.min(items.size(), MAX_CARDS);
	}

	public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
		final PocketShapeImageView image;
		final TextView name;

		public ViewHolder(View itemView) {
			super(itemView);
			image = itemView.findViewById(R.id.project_image_view);
			name = itemView.findViewById(R.id.pocket_project_name);
			if (image != null) {
				itemView.setOnClickListener(this);
			}
		}

		@Override
		public void onClick(View view) {
			int position = getAdapterPosition();
			if (position != RecyclerView.NO_POSITION && !isEmpty()) {
				listener.onProjectClick(items.get(position));
			}
		}
	}
}

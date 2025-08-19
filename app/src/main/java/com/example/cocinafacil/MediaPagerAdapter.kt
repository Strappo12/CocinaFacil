package com.example.cocinafacil

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.VideoView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.io.File

class MediaPagerAdapter(
    private val context: Context,
    private val mediaList: List<String>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_IMAGE = 0
        private const val TYPE_VIDEO = 1
    }

    override fun getItemViewType(position: Int): Int {
        val path = mediaList[position]
        return if (path.endsWith(".mp4") || path.endsWith(".3gp") || path.endsWith(".mkv")) TYPE_VIDEO else TYPE_IMAGE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_IMAGE) {
            val view = LayoutInflater.from(context).inflate(R.layout.item_imagen, parent, false)
            ImageViewHolder(view)
        } else {
            val view = LayoutInflater.from(context).inflate(R.layout.item_video, parent, false)
            VideoViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val path = mediaList[position]

        if (holder is ImageViewHolder) {
            Glide.with(context)
                .load(path)  // 🔄 ahora es una URL, no un File
                .placeholder(R.drawable.img_placeholder)
                .into(holder.imageView)
        } else if (holder is VideoViewHolder) {
            val uri = Uri.parse(path) // 🔄 si el video también es remoto
            holder.videoView.setVideoURI(uri)
            holder.videoView.setOnPreparedListener { mp ->
                mp.isLooping = true
                holder.videoView.start()
            }
        }
    }

    override fun getItemCount(): Int = mediaList.size

    class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageView)
    }

    class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val videoView: VideoView = itemView.findViewById(R.id.videoView)
    }
}

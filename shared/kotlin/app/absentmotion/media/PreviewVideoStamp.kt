package app.absentmotion.media

import app.absentmotion.model.LayerTrack
import app.absentmotion.model.Scene
import app.absentmotion.model.layerTracks

internal data class PreviewVideoStamp(val scene: Scene, val timeMs: Int, val playing: Boolean, val uri: String? = null) {
    fun matches(scene: Scene, timeMs: Int, playing: Boolean): Boolean =
        this.scene == scene && if (playing) this.playing || this.timeMs == timeMs else this.timeMs == timeMs
}

internal data class VideoSample(val track: LayerTrack, val timeMs: Double) {
    val layer get() = track.layer
    val scene get() = track.scene
}

private const val WARM_MS = 1000

internal fun Scene.videoSamples(timeMs: Int, playing: Boolean, warm: Boolean): List<VideoSample> {
    val tracks = layerTracks().filter { track -> track.layer.mediaFill?.let { it.video && !isMissing(it.uri) } == true }
    fun at(ms: Int, among: List<LayerTrack>) = among.mapNotNull { track -> track.timeAt(ms.toDouble(), true)?.let { VideoSample(track, it.ms) } }
    val now = at(timeMs, tracks)
    if (!warm) return now
    val rest = tracks.filter { track -> now.none { it.track === track } && track.endMs > timeMs - WARM_MS && track.startMs <= timeMs + WARM_MS }
    if (rest.isEmpty()) return now
    val frame = frameAt(timeMs)
    val steps = if (playing) listOf(1) else listOf(1, -1)
    val near = steps.flatMap { step ->
        val limit = if (playing && step > 0) 2 else 1
        val found = ArrayList<VideoSample>(limit)
        val seen = HashSet<Long>()
        for (offset in 1..fps * WARM_MS / 1000) {
            val target = frame + step * offset
            if (target < 0) break
            for (sample in at(frameStart(target), rest)) {
                if (seen.add(sample.layer.id)) found += sample
            }
            if (found.size >= limit) break
        }
        found
    }
    return now + near.distinctBy { it.layer.id }.filter { sample -> now.none { it.layer.id == sample.layer.id } }
}

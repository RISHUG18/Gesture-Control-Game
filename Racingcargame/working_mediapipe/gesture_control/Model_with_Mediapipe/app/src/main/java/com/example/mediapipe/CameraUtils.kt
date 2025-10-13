package com.example.mediapipe

import android.graphics.*
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream
import android.media.Image
import java.nio.ByteBuffer

/** Convert ImageProxy (YUV_420_888) to Bitmap with rotation + optional mirror */
fun ImageProxy.toBitmap(mirror: Boolean = true): Bitmap? {
    val image: Image = this.image ?: return null
    val nv21Buffer = yuv420888ToNv21(image)
    val yuvImage = YuvImage(nv21Buffer, ImageFormat.NV21, width, height, null)

    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, width, height), 100, out)
    val yuv = out.toByteArray()

    var bmp = BitmapFactory.decodeByteArray(yuv, 0, yuv.size) ?: return null

    // Apply rotation + optional mirror
    val matrix = Matrix()

    // Rotation (CameraX gives this info)
    if (imageInfo.rotationDegrees != 0) {
        matrix.postRotate(imageInfo.rotationDegrees.toFloat())
    }

    // Mirror horizontally if front camera
    if (mirror) {
        matrix.postScale(-1f, 1f, bmp.width / 2f, bmp.height / 2f)
    }

    bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)

    return bmp
}

/** Convert YUV_420_888 Image to NV21 ByteArray */
private fun yuv420888ToNv21(image: Image): ByteArray {
    val yBuffer: ByteBuffer = image.planes[0].buffer
    val uBuffer: ByteBuffer = image.planes[1].buffer
    val vBuffer: ByteBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)

    // Copy Y channel
    yBuffer.get(nv21, 0, ySize)

    // NV21 format requires V before U
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    return nv21
}

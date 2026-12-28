package com.stateoftheapp.soibite.order.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.stateoftheapp.soibite.SoiBiteApplication

// A Worker: Android calls its doWork when the time is over, also when the app is closed.
// This one says that the order is ready.
class ReadyWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as SoiBiteApplication).container
        container.orderRepository.finish(orderId = inputData.getLong(ORDER_ID, 0))
        return Result.success()
    }

    companion object {
        const val ORDER_ID = "order_id"
    }
}

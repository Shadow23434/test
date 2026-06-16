import android.content.Context
import com.ai.note.domain.model.AppError
import com.ai.note.taker.voice.recorder.master.R

fun AppError.getReadableMessage(context: Context): String = when (this) {
  is AppError.ApiException -> {
    when (this) {
      is AppError.ApiException.ServerException -> context.getString(R.string.error_server)
      is AppError.ApiException.NetworkException -> context.getString(R.string.error_network)
      is AppError.ApiException.TimeoutException -> context.getString(R.string.error_network)
      is AppError.ApiException.UnknownException -> context.getString(R.string.error_unknown)
    }
  }
  is AppError.UnknownException -> context.getString(R.string.error_unknown)
  is AppError.LocalStorageException -> {
    when (this) {
      is AppError.LocalStorageException.UnknownException -> context.getString(R.string.error_unknown)
      is AppError.LocalStorageException.DatabaseException -> context.getString(R.string.error_database)
      is AppError.LocalStorageException.FileException -> context.getString(R.string.error_file)
    }
  }
}

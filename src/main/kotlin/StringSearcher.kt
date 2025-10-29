import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

interface Occurrence {
    val file: Path
    val line: Int
    val offset: Int
}

class StringToSearchOccurrence(
    override val file: Path,
    override val line: Int,
    override val offset: Int) : Occurrence {
    override fun toString(): String {
        return "StringOccurrence(file=$file, line=$line, offset=$offset)"
    }
}

fun searchForTextOccurrences(
    stringToSearch: String,
    directory: Path
): Flow<Occurrence> = channelFlow {

    if (stringToSearch.isEmpty()) {
        return@channelFlow
    }

    if (!Files.exists(directory) || !Files.isDirectory(directory)) {
        return@channelFlow
    }

    val semaphore = Semaphore(100)

    withContext(Dispatchers.IO) {
        try {
            Files.walk(directory).use { stream ->
                stream.filter { Files.isRegularFile(it) }
                    .forEach { file ->
                        launch {
                            semaphore.withPermit {
                                try {
                                    Files.newBufferedReader(file).use { reader ->
                                        reader.lineSequence().forEachIndexed { index, line ->
                                            var pos = line.indexOf(stringToSearch)
                                            while (pos >= 0) {
                                                send(StringToSearchOccurrence(file, index + 1, pos))
                                                pos = line.indexOf(stringToSearch, pos + 1)
                                            }
                                        }
                                    }
                                } catch (_: IOException) {

                                }
                            }
                        }
                    }
            }
        } catch (_: IOException) {

        }
    }
}
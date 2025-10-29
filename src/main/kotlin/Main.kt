import kotlinx.coroutines.runBlocking
import java.nio.file.Paths

fun main(args: Array<String>) {
    val path =  Paths.get(".")
    val stringToSearch = "kangaroo"

    runBlocking {
        searchForTextOccurrences(stringToSearch, path).collect {
                occurrence -> println("$stringToSearch was found: $occurrence")
        }

    }

}
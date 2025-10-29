import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.writeText
import kotlin.test.*

class SearchForTextOccurrencesTest {

    private lateinit var tempDir: Path

    @BeforeTest
    fun setup() {
        tempDir = Files.createTempDirectory("search_test")
    }

    @AfterTest
    fun cleanup() {
        tempDir.toFile().deleteRecursively()
    }

    @Test
    fun `test single occurrence in single file`() = runBlocking {
        val file = tempDir.resolve("test.txt")
        file.writeText("Jet Brains")

        val results = searchForTextOccurrences("Brains", tempDir).toList()

        assertEquals(1, results.size)
        assertEquals(file, results[0].file)
        assertEquals(1, results[0].line)
        assertEquals(4, results[0].offset)
    }

    @Test
    fun `test multiple occurrences in single line`() = runBlocking {
        val file = tempDir.resolve("test.txt")
        file.writeText("cat cat cat")

        val results = searchForTextOccurrences("cat", tempDir).toList()

        assertEquals(3, results.size)
        assertEquals(0, results[0].offset)
        assertEquals(4, results[1].offset)
        assertEquals(8, results[2].offset)
    }

    @Test
    fun `test multiple lines`() = runBlocking {
        val file = tempDir.resolve("test.txt")
        file.writeText("line1 test\nline2 test\nline3")

        val results = searchForTextOccurrences("test", tempDir).toList()

        assertEquals(2, results.size)
        assertEquals(1, results[0].line)
        assertEquals(2, results[1].line)
    }

    @Test
    fun `test overlapping occurrences`() = runBlocking {
        val file = tempDir.resolve("test.txt")
        file.writeText("aaa")

        val results = searchForTextOccurrences("aa", tempDir).toList()

        assertEquals(2, results.size)
        assertEquals(0, results[0].offset)
        assertEquals(1, results[1].offset)
    }

    @Test
    fun `test empty string returns no results`() = runBlocking {
        val file = tempDir.resolve("test.txt")
        file.writeText("aaaaa aa")

        val results = searchForTextOccurrences("", tempDir).toList()

        assertEquals(0, results.size)
    }

    @Test
    fun `test non-existent directory returns no results`() = runBlocking {
        val results = searchForTextOccurrences("test", Paths.get("/non/existent/path")).toList()

        assertEquals(0, results.size)
    }

    @Test
    fun `test multiple files`() = runBlocking {
        tempDir.resolve("file1.txt").writeText("search here")
        tempDir.resolve("file2.txt").writeText("search there")
        tempDir.resolve("file3.txt").writeText("nothing")

        val results = searchForTextOccurrences("search", tempDir).toList()

        assertEquals(2, results.size)
    }

    @Test
    fun `test nested directories`() = runBlocking {
        val subDir = Files.createDirectory(tempDir.resolve("subdir"))
        tempDir.resolve("root.txt").writeText("find")
        subDir.resolve("nested.txt").writeText("find")

        val results = searchForTextOccurrences("find", tempDir).toList()

        assertEquals(2, results.size)
    }

    @Test
    fun `test case sensitive search`() = runBlocking {
        val file = tempDir.resolve("test.txt")
        file.writeText("Test test TEST")

        val results = searchForTextOccurrences("test", tempDir).toList()

        assertEquals(1, results.size)
        assertEquals(5, results[0].offset)
    }

    @Test
    fun `test no matches`() = runBlocking {
        val file = tempDir.resolve("test.txt")
        file.writeText("Jet Brains")

        val results = searchForTextOccurrences("xyz", tempDir).toList()

        assertEquals(0, results.size)
    }
}
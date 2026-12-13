import org.flywaydb.core.Flyway
import java.io.File

/** Only the generator's disposable reference file may be rebuilt. Never read the application URL. */
fun main(args: Array<String>) {
    val file = File(args[0])
    require(file.name == "reference.db" && file.parentFile.name == "build")
    file.parentFile.mkdirs()
    val staging = File.createTempFile("reference-", ".db", file.parentFile)
    try {
        Flyway.configure()
            .dataSource("jdbc:sqlite:${staging.absolutePath}", null, null)
            .locations("filesystem:${args[1]}")
            .load()
            .migrate()
        staging.copyTo(file, overwrite = true)
    } finally {
        staging.delete()
    }
}

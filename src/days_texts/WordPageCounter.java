package days_texts;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * Считает количество страниц в .docx через установленный MS Word — открывает
 * файл через COM-автоматизацию (PowerShell + Word.Application), спрашивает
 * ComputeStatistics(wdStatisticPages) и закрывает Word. Работает только на
 * Windows с установленным и зарегистрированным MS Word. LibreOffice
 * сознательно не используется.
 *
 * Как проверить отдельно от всей программы: скомпилируйте проект и вызовите
 * WordPageCounter.countPages(Paths.get("любой.docx")) — должно вернуть число.
 * Если Word открывается видимым окном и зависает — проверьте, не всплыло ли
 * диалоговое окно (например, о восстановлении файла); DisplayAlerts=0 должен
 * это предотвращать в большинстве случаев.
 */
public final class WordPageCounter {

    private static final int TIMEOUT_SECONDS = 60;

    private WordPageCounter() {
    }

    public static int countPages(Path docxPath) throws PageCountUnavailableException {
        Path script = null;
        try {
            script = writeScriptToTempFile();

            ProcessBuilder pb = new ProcessBuilder(
                    "powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass",
                    "-File", script.toString(),
                    docxPath.toAbsolutePath().toString()
            );
            Process process = pb.start();

            String stdout = readAll(process.getInputStream());
            String stderr = readAll(process.getErrorStream());

            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new PageCountUnavailableException("MS Word не ответил за " + TIMEOUT_SECONDS + " секунд");
            }
            if (process.exitValue() != 0) {
                throw new PageCountUnavailableException("Ошибка при обращении к MS Word: " + stderr.trim());
            }
            return Integer.parseInt(stdout.trim());
        } catch (IOException | InterruptedException | NumberFormatException e) {
            throw new PageCountUnavailableException(
                    "Не удалось посчитать страницы через MS Word. Проверьте, что Word установлен. (" + e.getMessage() + ")", e);
        } finally {
            if (script != null) {
                script.toFile().deleteOnExit();
            }
        }
    }

    private static Path writeScriptToTempFile() throws IOException {
        Path tmp = Files.createTempFile("days_texts_count_pages_", ".ps1");
        Files.write(tmp, PS_SCRIPT.getBytes(StandardCharsets.UTF_8));
        return tmp;
    }

    private static String readAll(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    // wdStatisticPages = 2 (Microsoft.Office.Interop.Word.WdStatistic)
    private static final String PS_SCRIPT =
            "param([Parameter(Mandatory=$true)][string]$Path)\n" +
            "$ErrorActionPreference = 'Stop'\n" +
            "$word = $null\n" +
            "$doc = $null\n" +
            "try {\n" +
            "    $word = New-Object -ComObject Word.Application\n" +
            "    $word.Visible = $false\n" +
            "    $word.DisplayAlerts = 0\n" +
            "    $doc = $word.Documents.Open($Path, $false, $true)\n" +
            "    $doc.Repaginate()\n" +
            "    $pages = $doc.ComputeStatistics(2)\n" +
            "    Write-Output $pages\n" +
            "} finally {\n" +
            "    if ($doc) { $doc.Close($false) }\n" +
            "    if ($word) { $word.Quit() }\n" +
            "    if ($doc) { [Runtime.InteropServices.Marshal]::ReleaseComObject($doc) | Out-Null }\n" +
            "    if ($word) { [Runtime.InteropServices.Marshal]::ReleaseComObject($word) | Out-Null }\n" +
            "}\n";
}

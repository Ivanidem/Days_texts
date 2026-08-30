package days_texts;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

/**
 * Точка входа. Забирает цитаты/притчи дня с azbyka.ru на неделю вперёд
 * (начиная с ближайшего понедельника — если сегодня уже понедельник, берётся
 * текущая неделя), собирает .docx и, если он получился больше двух страниц,
 * пытается его уплотнить (см. fitToTwoPages).
 */
public class Days_texts {

    private static final String[] DAY_LABELS =
            {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"};

    private static final String[] MONTHS_GENITIVE = {
            "января", "февраля", "марта", "апреля", "мая", "июня",
            "июля", "августа", "сентября", "октября", "ноября", "декабря"
    };

    private static final DateTimeFormatter URL_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        // не нужен GUI, зато на некоторых машинах без него надёжнее считаются метрики шрифта
        System.setProperty("java.awt.headless", "true");

        try {
            List<DayContent> week = fetchWeek();
            Path outputFile = Paths.get(buildFileName(week));

            fitToTwoPages(week, outputFile);

            System.out.println("Готово: " + outputFile.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Ошибка при формировании документа: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<DayContent> fetchWeek() throws IOException {
        LocalDate monday = nextOrCurrentMonday();

        List<DayContent> week = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            String isoDate = date.format(URL_DATE_FORMAT);

            System.out.println("Загружаю " + isoDate + " (" + DAY_LABELS[i] + ")...");

            ContentBlock quote = AzbykaScraper.fetch(isoDate, "div#right-bar", "div.widget.quote-of-day");
            ContentBlock parable = AzbykaScraper.fetch(isoDate, "div#pritcha", "div.brif");

            week.add(new DayContent(DAY_LABELS[i], isoDate, quote, parable));
        }
        return week;
    }

    private static LocalDate nextOrCurrentMonday() {
        LocalDate date = LocalDate.now();
        while (date.getDayOfWeek() != DayOfWeek.MONDAY) {
            date = date.plusDays(1);
        }
        return date;
    }

    private static String buildFileName(List<DayContent> week) {
        LocalDate start = LocalDate.parse(week.get(0).getDate(), URL_DATE_FORMAT);
        LocalDate end = LocalDate.parse(week.get(week.size() - 1).getDate(), URL_DATE_FORMAT);
        return formatRussianDate(start, false) + " по " + formatRussianDate(end, true) + ".docx";
    }

    private static String formatRussianDate(LocalDate date, boolean withYear) {
        String day = String.format("%02d", date.getDayOfMonth());
        String result = day + " " + MONTHS_GENITIVE[date.getMonthValue() - 1];
        if (withYear) {
            result += " " + date.getYear();
        }
        return result;
    }

    /**
     * Собирает документ и, если он не помещается в 2 страницы, последовательно
     * уплотняет дни начиная с воскресенья: сперва склеивает абзацы притчи и
     * цитаты каждого дня в один текст без разрывов, а если этого мало —
     * начинает уменьшать шрифт на 1pt за проход, тоже с конца недели, и
     * повторяет проходы, пока это помогает.
     *
     * Требует установленного MS Word (см. WordPageCounter). Если посчитать
     * страницы не получилось — документ сохраняется как есть, без уплотнения,
     * с сообщением в консоль.
     */
    private static void fitToTwoPages(List<DayContent> week, Path outputFile) throws IOException {
        final int maxPages = 2;

        saveDocx(week, outputFile);

        int pages;
        try {
            pages = WordPageCounter.countPages(outputFile);
        } catch (PageCountUnavailableException e) {
            System.out.println("Подгонка под " + maxPages + " страницы пропущена: " + e.getMessage());
            return;
        }

        if (pages <= maxPages) {
            return;
        }

        System.out.println("Документ занимает " + pages + " стр., уплотняю...");

        // Фаза 1: убираем разрывы абзацев внутри дня, начиная с воскресенья
        for (int i = week.size() - 1; i >= 0 && pages > maxPages; i--) {
            week.get(i).makeCompact();
            pages = rebuildAndRecount(week, outputFile);
        }

        // Фаза 2: уменьшаем шрифт на 1pt за проход, начиная с воскресенья;
        // проходы повторяются, пока это ещё даёт эффект и есть куда уменьшать
        boolean progress = true;
        while (pages > maxPages && progress) {
            progress = false;
            for (int i = week.size() - 1; i >= 0 && pages > maxPages; i--) {
                DayContent day = week.get(i);
                if (day.canShrinkFont()) {
                    day.shrinkFont();
                    progress = true;
                    pages = rebuildAndRecount(week, outputFile);
                }
            }
        }

        if (pages > maxPages) {
            System.out.println("Не удалось автоматически уместить документ в " + maxPages
                    + " страницы, сейчас " + pages + " стр.");
        } else {
            System.out.println("Уместилось в " + pages + " стр.");
        }
    }

    private static int rebuildAndRecount(List<DayContent> week, Path outputFile) throws IOException {
        saveDocx(week, outputFile);
        try {
            return WordPageCounter.countPages(outputFile);
        } catch (PageCountUnavailableException e) {
            // Word был доступен на предыдущем шаге, поэтому это маловероятно,
            // но на всякий случай прекращаем попытки и оставляем файл как есть
            System.out.println("Подгонка прервана: " + e.getMessage());
            return 0;
        }
    }

    private static void saveDocx(List<DayContent> week, Path outputFile) throws IOException {
        try (XWPFDocument doc = WeeklyDocumentBuilder.build(week);
             FileOutputStream out = new FileOutputStream(outputFile.toFile())) {
            doc.write(out);
        }
    }
}

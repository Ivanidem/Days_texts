package days_texts;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

/**
 * Забирает текст цитаты/притчи дня со страницы azbyka.ru/days/&lt;дата&gt;.
 * Раньше эта логика жила в Text_miner и была завязана на параллельные
 * массивы по 7 дней (text_miner.day = i; text_miner.date = ...; и т.д.);
 * теперь это просто статический метод, который для одной даты и пары
 * селекторов возвращает готовый ContentBlock.
 */
public final class AzbykaScraper {

    private static final String BASE_URL = "https://azbyka.ru/days/";
    private static final int TIMEOUT_MS = 15000;

    private AzbykaScraper() {
    }

    /**
     * @param date                дата в формате yyyy-MM-dd
     * @param headerSelector      внешний селектор блока, например "div#pritcha"
     * @param underHeaderSelector внутренний селектор нужного виджета, например "div.brif"
     */
    public static ContentBlock fetch(String date, String headerSelector, String underHeaderSelector) throws IOException {
        Document doc = Jsoup.connect(BASE_URL + date).timeout(TIMEOUT_MS).get();

        Elements block = doc.select(headerSelector).select(underHeaderSelector);
        if (block.isEmpty()) {
            return ContentBlock.empty();
        }

        // убираем заголовок виджета (div.widget-title) — он не часть текста
        block.select("div.widget-title").remove();

        // автор указан отдельным <p style="...right;...">, выдёргиваем и убираем из текста
        Elements authorEl = block.select("p[style*=right;]");
        String author = "";
        if (!authorEl.isEmpty()) {
            author = authorEl.text();
            authorEl.remove();
        }

        // <br> и концы абзацев превращаем в маркер "/n", чтобы затем безопасно
        // разбить сплошной текст на смысловые куски (в исходном тексте такой
        // подстроки не встречается, поэтому она безопасна как разделитель)
        String html = block.html()
                .replaceAll("(?i)<br\\s*/?>", "/n")
                .replaceAll("</p>", "/n</p>");
        block.html(html);

        List<String> paragraphs = new ArrayList<>();
        for (String part : block.text().split("/n ?")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                paragraphs.add(trimmed);
            }
        }

        return new ContentBlock(paragraphs, author);
    }
}

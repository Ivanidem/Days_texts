package days_texts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Один смысловой блок текста, снятый со страницы дня: либо цитата дня,
 * либо притча дня. Хранит текст, разбитый на исходные абзацы (как они были
 * разделены на сайте: по &lt;br&gt; и &lt;/p&gt;), и автора, если он был указан.
 */
public final class ContentBlock {

    private final List<String> paragraphs;
    private final String author;

    public ContentBlock(List<String> paragraphs, String author) {
        this.paragraphs = paragraphs == null ? Collections.emptyList() : new ArrayList<>(paragraphs);
        this.author = author == null ? "" : author.trim();
    }

    public static ContentBlock empty() {
        return new ContentBlock(Collections.emptyList(), "");
    }

    public boolean isEmpty() {
        return paragraphs.isEmpty();
    }

    public List<String> getParagraphs() {
        return Collections.unmodifiableList(paragraphs);
    }

    /** Все абзацы блока, склеенные в один сплошной текст (для "компактного" режима подгонки под 2 страницы). */
    public String joined() {
        return String.join(" ", paragraphs).trim();
    }

    public String getAuthor() {
        return author;
    }

    public boolean hasAuthor() {
        return !author.isEmpty();
    }
}

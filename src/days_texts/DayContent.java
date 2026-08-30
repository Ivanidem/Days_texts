package days_texts;

/**
 * Всё, что нужно для одного дня недели: название дня, дата, цитата дня и
 * притча дня, а также параметры "уплотнения", которые меняет алгоритм
 * подгонки документа под две страницы (см. Days_texts.fitToTwoPages).
 *
 * Идея: DayContent ничего не знает про вёрстку и про то, как считаются
 * страницы — он просто хранит текущее "состояние" дня (обычный/компактный,
 * какой сейчас размер шрифта), а WeeklyDocumentBuilder уже решает, как это
 * отрисовать.
 */
public final class DayContent {

    public static final int BASE_BODY_FONT_SIZE = 13;
    public static final int BASE_AUTHOR_FONT_SIZE = 11;
    public static final int MIN_BODY_FONT_SIZE = 9;
    public static final int MIN_AUTHOR_FONT_SIZE = 8;

    private final String dayLabel;
    private final String date;
    private final ContentBlock quote;
    private final ContentBlock parable;

    // Состояние, которое меняет алгоритм подгонки под 2 страницы:
    private boolean compact = false;   // true = абзацы склеены в один, без разрывов между ними
    private int fontReduction = 0;     // на сколько пунктов уменьшен шрифт относительно базового

    public DayContent(String dayLabel, String date, ContentBlock quote, ContentBlock parable) {
        this.dayLabel = dayLabel;
        this.date = date;
        this.quote = quote;
        this.parable = parable;
    }

    public String getDayLabel() {
        return dayLabel;
    }

    public String getDate() {
        return date;
    }

    public ContentBlock getQuote() {
        return quote;
    }

    public ContentBlock getParable() {
        return parable;
    }

    public boolean isCompact() {
        return compact;
    }

    /** Склеить абзацы притчи и цитаты этого дня в один текст без разрывов. */
    public void makeCompact() {
        compact = true;
    }

    public boolean canShrinkFont() {
        return getBodyFontSize() > MIN_BODY_FONT_SIZE;
    }

    /** Уменьшить шрифт текста этого дня на 1pt (если ещё есть куда). */
    public void shrinkFont() {
        if (canShrinkFont()) {
            fontReduction++;
        }
    }

    public int getBodyFontSize() {
        return BASE_BODY_FONT_SIZE - fontReduction;
    }

    public int getAuthorFontSize() {
        return Math.max(BASE_AUTHOR_FONT_SIZE - fontReduction, MIN_AUTHOR_FONT_SIZE);
    }
}

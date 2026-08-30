package days_texts;

import java.awt.Font;
import java.awt.font.FontRenderContext;

/**
 * Оценивает ширину текста в пунктах для заданного шрифта — нужно, чтобы
 * понять, поместится ли имя автора в конце последней строки цитаты/притчи.
 *
 * Это приближение через java.awt.Font: если в системе установлен реальный
 * Times New Roman (как в Windows рядом с MS Word), метрики будут довольно
 * точными. Полного совпадения с версткой Word это не гарантирует — но для
 * решения "переносить автора на новую строку или нет" точности достаточно,
 * тем более что WeeklyDocumentBuilder всегда берёт ширину с запасом
 * (см. SAFETY_FACTOR), т.е. в сомнительных случаях уходит в более безопасный
 * вариант с переносом на новую строку.
 */
final class TextMetrics {

    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    private TextMetrics() {
    }

    static double widthPt(String text, String family, int sizePt, boolean bold, boolean italic) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        int style = Font.PLAIN | (bold ? Font.BOLD : 0) | (italic ? Font.ITALIC : 0);
        Font font = new Font(family, style, sizePt);
        return font.getStringBounds(text, FRC).getWidth();
    }
}

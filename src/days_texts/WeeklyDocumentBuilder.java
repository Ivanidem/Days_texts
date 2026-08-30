package days_texts;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTabStop;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTabJc;

/**
 * Собирает итоговый .docx из списка DayContent. Ничего не знает о том, как
 * эти данные были получены (см. AzbykaScraper) и как подгоняются под
 * 2 страницы (см. Days_texts.fitToTwoPages) — только вёрстка.
 */
public final class WeeklyDocumentBuilder {

    // ===== геометрия страницы: A4, узкие поля (как в исходнике) =====
    private static final int PAGE_WIDTH_TWIPS = 11906;
    private static final int PAGE_HEIGHT_TWIPS = 16838;
    private static final int MARGIN_LEFT_TWIPS = 565;
    private static final int MARGIN_RIGHT_TWIPS = 425;
    private static final int MARGIN_TOP_TWIPS = 455;
    private static final int MARGIN_BOTTOM_TWIPS = 425;
    private static final int TEXT_AREA_WIDTH_TWIPS = PAGE_WIDTH_TWIPS - MARGIN_LEFT_TWIPS - MARGIN_RIGHT_TWIPS;
    private static final double TEXT_AREA_WIDTH_PT = TEXT_AREA_WIDTH_TWIPS / 20.0;

    // ===== шрифты и надписи =====
    private static final String FONT_FAMILY = "Times New Roman";
    private static final int HEADER_FONT_SIZE = 14;
    private static final String LABEL_QUOTE = "Цитата дня";
    private static final String LABEL_PARABLE = "Притча дня";

    // позиция табуляции для "Цитата дня" в строке дня недели — подобрано визуально
    private static final int HEADER_TAB_POS_TWIPS = 5640;

    // отступ первой строки абзаца притчи/цитаты (раньше это был run.addTab() без стиля)
    private static final int FIRST_LINE_INDENT_TWIPS = 720;

    // на сколько завышаем расчётную ширину текста, чтобы не промахнуться из-за
    // приближённости измерения шрифта (см. TextMetrics) — чем больше, тем чаще
    // выбирается более безопасный вариант с переносом автора на новую строку
    private static final double SAFETY_FACTOR = 1.05;
    private static final double MIN_GAP_PT = 8.0;

    private WeeklyDocumentBuilder() {
    }

    public static XWPFDocument build(List<DayContent> week) {
        XWPFDocument doc = new XWPFDocument();
        setupPage(doc);
        for (DayContent day : week) {
            appendDay(doc, day);
        }
        return doc;
    }

    private static void appendDay(XWPFDocument doc, DayContent day) {
        appendDayHeader(doc, day.getDayLabel());
        appendBlockBody(doc, day, day.getQuote());

        appendCenteredLabel(doc, LABEL_PARABLE);
        appendBlockBody(doc, day, day.getParable());
    }

    private static void appendDayHeader(XWPFDocument doc, String dayLabel) {
        XWPFParagraph paragraph = doc.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBetween(1);
        paragraph.setSpacingAfter(0);

        CTTabStop tabStop = paragraph.getCTP().getPPr().addNewTabs().addNewTab();
        tabStop.setVal(STTabJc.CENTER);
        tabStop.setPos(BigInteger.valueOf(HEADER_TAB_POS_TWIPS));

        XWPFRun run = paragraph.createRun();
        run.setFontFamily(FONT_FAMILY);
        run.setFontSize(HEADER_FONT_SIZE);
        run.setBold(true);
        run.setItalic(true);
        run.setText(dayLabel);
        run.addTab();
        run.setText(LABEL_QUOTE);
    }

    private static void appendCenteredLabel(XWPFDocument doc, String label) {
        XWPFParagraph paragraph = doc.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        paragraph.setSpacingBetween(1);
        paragraph.setSpacingAfter(0);

        XWPFRun run = paragraph.createRun();
        run.setFontFamily(FONT_FAMILY);
        run.setFontSize(HEADER_FONT_SIZE);
        run.setBold(true);
        run.setText(label);
    }

    private static void appendBlockBody(XWPFDocument doc, DayContent day, ContentBlock block) {
        if (block.isEmpty()) {
            return;
        }

        // в компактном режиме все абзацы склеены в один — без разрывов между ними
        List<String> chunks = day.isCompact()
                ? Collections.singletonList(block.joined())
                : block.getParagraphs();

        int bodyFontSize = day.getBodyFontSize();
        int authorFontSize = day.getAuthorFontSize();

        for (int i = 0; i < chunks.size(); i++) {
            boolean isLast = (i == chunks.size() - 1);
            String chunkText = chunks.get(i);

            XWPFParagraph paragraph = doc.createParagraph();
            paragraph.setAlignment(ParagraphAlignment.BOTH);
            paragraph.setSpacingBetween(1);
            paragraph.setSpacingAfter(0);
            paragraph.setIndentationFirstLine(FIRST_LINE_INDENT_TWIPS);

            XWPFRun run = paragraph.createRun();
            run.setFontFamily(FONT_FAMILY);
            run.setFontSize(bodyFontSize);
            run.setText(chunkText);

            if (isLast && block.hasAuthor()) {
                appendAuthor(doc, paragraph, chunkText, block.getAuthor(), bodyFontSize, authorFontSize);
            }
        }
    }

    /**
     * Дописывает автора либо в конец текущей строки — с выравниванием по
     * правому краю через табуляцию, — либо, если не помещается, отдельным
     * абзацем с выравниванием по правому краю.
     *
     * Решение принимается по расчётной ширине ПОСЛЕДНЕГО куска текста: если он
     * сам по себе (с учётом отступа первой строки) укладывается в одну строку
     * и после него ещё остаётся место на автора — text.addTab() поставит
     * автора вплотную к правому краю. Если кусок текста длинный и всё равно
     * перенесётся Word'ом на несколько строк — надёжно предсказать, где
     * закончится последняя визуальная строка, нельзя, поэтому в этом случае
     * сразу используется безопасный вариант с отдельной строкой.
     */
    private static void appendAuthor(XWPFDocument doc, XWPFParagraph lastParagraph, String chunkText,
                                      String author, int bodyFontSize, int authorFontSize) {

        double indentPt = FIRST_LINE_INDENT_TWIPS / 20.0;
        double chunkWidthPt = TextMetrics.widthPt(chunkText, FONT_FAMILY, bodyFontSize, false, false) * SAFETY_FACTOR;
        double authorWidthPt = TextMetrics.widthPt(author, FONT_FAMILY, authorFontSize, false, true) * SAFETY_FACTOR;

        boolean fitsOnSameLine = (indentPt + chunkWidthPt + MIN_GAP_PT + authorWidthPt) <= TEXT_AREA_WIDTH_PT;

        if (fitsOnSameLine) {
            addRightTabStop(lastParagraph);
            XWPFRun authorRun = lastParagraph.createRun();
            authorRun.setFontFamily(FONT_FAMILY);
            authorRun.setFontSize(authorFontSize);
            authorRun.setItalic(true);
            authorRun.addTab();
            authorRun.setText(author);
        } else {
            XWPFParagraph authorParagraph = doc.createParagraph();
            authorParagraph.setAlignment(ParagraphAlignment.RIGHT);
            authorParagraph.setSpacingBetween(1);
            authorParagraph.setSpacingAfter(0);

            XWPFRun authorRun = authorParagraph.createRun();
            authorRun.setFontFamily(FONT_FAMILY);
            authorRun.setFontSize(authorFontSize);
            authorRun.setItalic(true);
            authorRun.setText(author);
        }
    }

    private static void addRightTabStop(XWPFParagraph paragraph) {
        CTPPr ppr = paragraph.getCTP().getPPr();
        if (ppr == null) {
            ppr = paragraph.getCTP().addNewPPr();
        }
        CTTabStop tabStop = ppr.addNewTabs().addNewTab();
        tabStop.setVal(STTabJc.RIGHT);
        tabStop.setPos(BigInteger.valueOf(TEXT_AREA_WIDTH_TWIPS));
    }

    private static void setupPage(XWPFDocument doc) {
        CTSectPr sectPr = doc.getDocument().getBody().getSectPr();
        if (sectPr == null) {
            sectPr = doc.getDocument().getBody().addNewSectPr();
        }

        CTPageSz pageSz = sectPr.getPgSz();
        if (pageSz == null) {
            pageSz = sectPr.addNewPgSz();
        }
        pageSz.setW(BigInteger.valueOf(PAGE_WIDTH_TWIPS));
        pageSz.setH(BigInteger.valueOf(PAGE_HEIGHT_TWIPS));

        CTPageMar pageMar = sectPr.getPgMar();
        if (pageMar == null) {
            pageMar = sectPr.addNewPgMar();
        }
        pageMar.setLeft(BigInteger.valueOf(MARGIN_LEFT_TWIPS));
        pageMar.setRight(BigInteger.valueOf(MARGIN_RIGHT_TWIPS));
        pageMar.setTop(BigInteger.valueOf(MARGIN_TOP_TWIPS));
        pageMar.setBottom(BigInteger.valueOf(MARGIN_BOTTOM_TWIPS));
        pageMar.setHeader(BigInteger.valueOf(720));
        pageMar.setFooter(BigInteger.valueOf(720));
        pageMar.setGutter(BigInteger.valueOf(0));
    }
}

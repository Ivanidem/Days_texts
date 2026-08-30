/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package days_texts;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
//import org.jsoup.nodes.Element;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import java.text.DateFormatSymbols;
import java.io.FileOutputStream;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTabStop;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTabJc;

/**
 *
 * @author ivani
 */
public class Days_texts {

    public static void main(String[] args) throws URISyntaxException, IOException, InvalidFormatException {

        Calendar calendar = Calendar.getInstance();//new GregorianCalendar();
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        System.out.println(df.format(calendar.getTime()));
        //понедельник начинается с 2. устанавливаем calendar на понедельник следующей недели
        int i = calendar.get(Calendar.DAY_OF_WEEK);
        while (i != 2) {
            calendar.add(Calendar.DAY_OF_MONTH, +1);
            i = calendar.get(Calendar.DAY_OF_WEEK);
        }
         
        //calendar.add(Calendar.DAY_OF_MONTH, +7);
        
        String [] days = new String [] {"Понедельник","Вторник","Среда","Четверг","Пятница","Суббота","Воскресенье"};
        Text_miner text_miner_pritchi = new Text_miner();
        //text_miner_pritchi.check_text = new String[]{"pritcha_one","pritcha_two","pritcha_three","pritcha_four","pritcha_five","pritcha_six","pritcha_seven"};
        //text_miner_pritchi.check_author = new String[] {"author_p_one","author_p_two","author_p_three","author_p_four","author_p_five","author_p_six","author_p_seven"};
    
        Text_miner text_miner_quote = new Text_miner();
        //text_miner_quote.check_text = new String[] {"quoteone","quote_two","quote_three","quote_four","quote_five","quote_six","quote_seven"};
        //text_miner_quote.check_author = new String[] {"z","author_q_two","author_q_three","author_q_four","author_q_five","author_q_six","author_q_seven"};
        
        for (i = 0; i < 7; i++) {
            String date = df.format(calendar.getTime());
           
            //pritchi
            text_miner_pritchi.day = i;
            text_miner_pritchi.date = date;
            text_miner_pritchi.header = "div#pritcha";
            text_miner_pritchi.under_header = "div.brif";
            text_miner_pritchi.catch_taxt();
            
            //quotes
            text_miner_quote.day = i;
            text_miner_quote.date = date;
            text_miner_quote.header = "div#right-bar";
            text_miner_quote.under_header = "div.widget.quote-of-day";//div.widget-title   "div.box.quote-of-day"
            text_miner_quote.catch_taxt();
            
            System.out.println("DAY_OF_MONTH: " + calendar.get(Calendar.DAY_OF_MONTH));
            calendar.add(Calendar.DAY_OF_MONTH, +1);
        }
    
        //File file = new File("document.docx");
        //FileInputStream fis = new FileInputStream(file.getAbsolutePath());
        XWPFDocument doc = new XWPFDocument();
        
        CTSectPr sectPr = doc.getDocument().getBody().getSectPr();
        if (sectPr == null) sectPr = doc.getDocument().getBody().addNewSectPr();
        
        CTPageMar pageMar = sectPr.getPgMar();
        if (pageMar == null) pageMar = sectPr.addNewPgMar();
        pageMar.setLeft(BigInteger.valueOf(565)); //720 TWentieths of an Inch Point (Twips) = 720/20 = 36 pt = 36/72 = 0.5"
        pageMar.setRight(BigInteger.valueOf(425));
        pageMar.setTop(BigInteger.valueOf(455));
        pageMar.setBottom(BigInteger.valueOf(425));
        pageMar.setFooter(BigInteger.valueOf(720));
        pageMar.setHeader(BigInteger.valueOf(720));
        pageMar.setGutter(BigInteger.valueOf(0));

//doc.getStyles().getDefaultRunStyle().getFontSizeAsDouble();


        //XWPFDocument doc = new XWPFDocument(OPCPackage.open("template.docx"));
        for (i = 0; i < 7; i++) {           
            //doc = replaceTextFor(doc, text_miner_pritchi, i);
            //doc = replaceTextFor(doc, text_miner_quote, i);
            
            doc = add_to_doc(doc, text_miner_pritchi, text_miner_quote, i, days);
        }
        
        //формирование имени файла с использованием календаря
        DateFormat df_file_0 = new SimpleDateFormat("dd MMMM", myDateFormatSymbols);
        DateFormat df_file_1 = new SimpleDateFormat("dd MMMM yyyy", myDateFormatSymbols);
        calendar.add(Calendar.DAY_OF_MONTH, -7);
        String Output_file_0 = df_file_0.format(calendar.getTime());
        calendar.add(Calendar.DAY_OF_MONTH, +6);
        String Output_file_1 = df_file_1.format(calendar.getTime());
        doc.write(new FileOutputStream(new File(Output_file_0 + " по " + Output_file_1 + ".docx")));
    }
    
    
    //private static XWPFDocument replaceTextFor(XWPFDocument doc3, String findText, String replaceText, String [][] pritchi, int num) throws  IOException, InvalidFormatException 
    private static XWPFDocument replaceTextFor(XWPFDocument doc3, Text_miner text_miner, int num) throws  IOException, InvalidFormatException 
    
    {
                //XWPFDocument doc3 = new XWPFDocument(OPCPackage.open("template.docx"));
       //Map<String, String> formats = new HashMap<String, String>();
       for (XWPFParagraph p1 : doc3.getParagraphs()) {
           List<XWPFRun> runs = p1.getRuns();
           if (runs != null) {
               for (XWPFRun r : runs) {
                   String text = r.getText(0);
                   if (text != null && text.contains(text_miner.check_text[num])){
                       
                       String replace = text.replace(text_miner.check_text[num], text_miner.text[num][0]);
                       r.setText(replace, 0);
                       for (int i = 1; i < text_miner.text[num].length; i++) {
                           // add break and insert new text
                           r.addBreak();
                           r.addTab();
                           r.setText(text_miner.text[num][i]);
                       }
                   }
                   if (text != null && text.contains(text_miner.check_author[num])){
                       text = text.replace(text_miner.check_author[num], text_miner.author_str[num]);
                       r.setText(text, 0); //removeTab
                   }
               }
           }
       }
        return doc3;
        
        
    }

     private static XWPFDocument add_to_doc (XWPFDocument doc, Text_miner text_miner_pritchi, Text_miner text_miner_quote, int num, String [] days) throws  IOException, InvalidFormatException 
    
    {
        XWPFParagraph paragraph = doc.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBetween(1);
        paragraph.setSpacingAfter(0);
        //добавление табуляции
        int twipsPerInch = 1880; //measurement unit for tab stop pos is twips (twentieth of an inch point) 1440. норм - 1880
        CTTabStop tabStop = paragraph.getCTP().getPPr().addNewTabs().addNewTab();
        tabStop.setVal(STTabJc.CENTER);
        tabStop.setPos(BigInteger.valueOf(3 * twipsPerInch));
        
        XWPFRun run = paragraph.createRun();
        run.setFontSize(14);
        run.setItalic(true);
        run.setBold(true);
        run.setFontFamily("Times New Roman");
        run.setText(days[num]);
        run.addTab();
        //переброс сделать
        run.setText("Цитата дня");
        if (text_miner_quote.text[num][0]!= null && text_miner_quote.text[num][0]!="") {
            for (int i = 0; i < text_miner_quote.text[num].length; i++) {
                paragraph = doc.createParagraph();
                paragraph.setSpacingBetween(1);
                paragraph.setSpacingAfter(0);
                paragraph.setAlignment(ParagraphAlignment.BOTH);
                run = paragraph.createRun();
                run.setFontFamily("Times New Roman");
                run.setFontSize(13);
                run.addTab();
                run.setText(text_miner_quote.text[num][i]);
                if (text_miner_quote.text[num].length == i + 1) {
                    if (text_miner_quote.author_str[num] != null && text_miner_quote.author_str[num] != "") {
                        run = paragraph.createRun();
                        run.setFontFamily("Times New Roman");
                        run.setFontSize(11);
                        run.setItalic(true);
                        run.addTab();
                        run.setText(text_miner_quote.author_str[num]);
                    }
                }
            }
        }
               
        paragraph = doc.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        paragraph.setSpacingBetween(1);
        paragraph.setSpacingAfter(0);
        run = paragraph.createRun();
        run.setFontFamily("Times New Roman");
        run.setFontSize(14);
        run.setBold(true);
        run.setText("Притча дня");
        if (text_miner_pritchi.text[num][0]!= null && text_miner_pritchi.text[num][0]!="") {
            for (int i = 0; i < text_miner_pritchi.text[num].length; i++) {
                paragraph = doc.createParagraph();
                paragraph.setSpacingBetween(1);
                paragraph.setSpacingAfter(0);
                paragraph.setAlignment(ParagraphAlignment.BOTH);
                run = paragraph.createRun();
                run.setFontFamily("Times New Roman");
                run.setFontSize(13);
                run.addTab();
                run.setText(text_miner_pritchi.text[num][i]);
                if (text_miner_pritchi.text[num].length == i + 1) {
                    if (text_miner_pritchi.author_str[num] != null && text_miner_pritchi.author_str[num] != "") {
                        run = paragraph.createRun();
                        run.setFontFamily("Times New Roman");
                        run.setFontSize(11);
                        run.setItalic(true);
                        run.addTab();
                        run.setText(text_miner_pritchi.author_str[num]);
                    }
                }
            }
        }
        
        
        return doc;
    }
    
    
    
    private static final DateFormatSymbols myDateFormatSymbols = new DateFormatSymbols(){

        @Override
        public String[] getMonths() {
            return new String[]{"января", "февраля", "марта", "апреля", "мая", "июня",
                "июля", "августа", "сентября", "октября", "ноября", "декабря"};
        }
        
    };
 
}

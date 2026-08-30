/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package days_texts;

import java.io.IOException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
//import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 *
 * @author ivani
 */
public class Text_miner {
    String header;
    String under_header;
    String date;
    int day;
    String [][] text = new String [7][100];
    String [] author_str = new String [7];
    
    
    //for check
    String [] check_text;
    String [] check_author;
    
    public void catch_taxt() throws IOException {
        //add exeption timeout connect
        Document doc = Jsoup.connect("https://azbyka.ru/days/" + date).get(); //2023-07-07 + date) //2023-07-26
        author_str[day] = null;
        Elements select_text = doc.select(header);//div.box.quote-of-day div#pritcha
        select_text = select_text.select(under_header);//div.widget-title
        if (!select_text.isEmpty()) {
            //del header quotes
            select_text.select("div.widget-title").remove();

            //author
            Elements author = select_text.select("p[style*=right;]"); // style~=^text-align: right;*$|^text-align:right;*$   "p[style^=text-align: right;]"
            if (!author.isEmpty()) {
                author_str[day] = author.text();
                select_text.select("p[style*=right;]").remove();
            }
            if (author.isEmpty()) {
                author_str[day] = "";
            }

            select_text.html(select_text.html().replaceAll("<br>", "/n"));
            select_text.html(select_text.html().replaceAll("</p>", "/n</p>"));
            text[day] = select_text.text().split("/n ?");
        }
        if (select_text.isEmpty()) {
            text[day][0]="";
        }
    }
    
}

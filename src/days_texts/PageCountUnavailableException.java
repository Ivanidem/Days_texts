package days_texts;

/**
 * Не удалось узнать количество страниц документа через MS Word
 * (Word не установлен/не зарегистрирован, COM недоступен, файл занят и т.п.).
 */
public class PageCountUnavailableException extends Exception {

    public PageCountUnavailableException(String message) {
        super(message);
    }

    public PageCountUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

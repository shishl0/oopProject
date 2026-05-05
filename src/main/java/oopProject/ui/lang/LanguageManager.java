package oopProject.utils;

import java.util.HashMap;
import java.util.Map;


public final class LanguageManager {

    public enum Language { EN, RU, KZ }

    private Language currentLanguage = Language.EN;
    private final Map<Language, Map<String, String>> messages;

    private static final class Holder {
        private static final LanguageManager INSTANCE = new LanguageManager();
    }

    private LanguageManager() {
        messages = new HashMap<>();
        messages.put(Language.EN, buildEN());
        messages.put(Language.RU, buildRU());
        messages.put(Language.KZ, buildKZ());
    }

    public static LanguageManager getInstance() { return Holder.INSTANCE; }

    public void setLanguage(Language lang) {
        this.currentLanguage = lang;
    }

    public Language getLanguage() { return currentLanguage; }

    
    public String get(String key) {
        Map<String, String> current = messages.get(currentLanguage);
        if (current != null && current.containsKey(key)) return current.get(key);
        Map<String, String> en = messages.get(Language.EN);
        return en != null ? en.getOrDefault(key, "[" + key + "]") : "[" + key + "]";
    }

    private Map<String, String> buildEN() {
        Map<String, String> m = new HashMap<>();
        m.put("menu.login",      "[1] Login");
        m.put("menu.exit",       "[0] Exit");
        m.put("menu.logout",     "[0] Logout");
        m.put("menu.transcript", "[1] View Transcript");
        m.put("menu.register",   "[2] Register for a Course");
        m.put("menu.drop",       "[3] Drop a Course");
        m.put("menu.journal",    "[4] Browse University Journal");
        m.put("menu.research",   "[5] Research Options");
        m.put("menu.password",   "[6] Change Password");
        m.put("prompt.id",       "Enter your ID   : ");
        m.put("prompt.password", "Enter password  : ");
        m.put("msg.welcome",     "Welcome");
        m.put("msg.goodbye",     "Goodbye!");
        m.put("msg.invalid",     "Invalid option. Choose from the menu.");
        m.put("err.login",       "Login failed");
        m.put("banner.title",    "КБТУ — University Management System");
        m.put("lang.name",       "English");
        return m;
    }

    private Map<String, String> buildRU() {
        Map<String, String> m = new HashMap<>();
        m.put("menu.login",      "[1] Войти");
        m.put("menu.exit",       "[0] Выход");
        m.put("menu.logout",     "[0] Выйти");
        m.put("menu.transcript", "[1] Посмотреть транскрипт");
        m.put("menu.register",   "[2] Записаться на курс");
        m.put("menu.drop",       "[3] Отчислиться с курса");
        m.put("menu.journal",    "[4] Журнал университета");
        m.put("menu.research",   "[5] Исследования");
        m.put("menu.password",   "[6] Сменить пароль");
        m.put("prompt.id",       "Введите ваш ID   : ");
        m.put("prompt.password", "Введите пароль  : ");
        m.put("msg.welcome",     "Добро пожаловать");
        m.put("msg.goodbye",     "До свидания!");
        m.put("msg.invalid",     "Неверный пункт меню.");
        m.put("err.login",       "Ошибка входа");
        m.put("banner.title",    "КБТУ — Система управления университетом");
        m.put("lang.name",       "Русский");
        return m;
    }

    private Map<String, String> buildKZ() {
        Map<String, String> m = new HashMap<>();
        m.put("menu.login",      "[1] Кіру");
        m.put("menu.exit",       "[0] Шығу");
        m.put("menu.logout",     "[0] Шығу");
        m.put("menu.transcript", "[1] Транскриптті қарау");
        m.put("menu.register",   "[2] Курсқа жазылу");
        m.put("menu.drop",       "[3] Курстан шығу");
        m.put("menu.journal",    "[4] Университет журналы");
        m.put("menu.research",   "[5] Зерттеу");
        m.put("menu.password",   "[6] Парольді өзгерту");
        m.put("prompt.id",       "ID енгізіңіз   : ");
        m.put("prompt.password", "Парольді енгізіңіз  : ");
        m.put("msg.welcome",     "Қош келдіңіз");
        m.put("msg.goodbye",     "Сау болыңыз!");
        m.put("msg.invalid",     "Қате таңдау.");
        m.put("err.login",       "Кіру қатесі");
        m.put("banner.title",    "КБТУ — Университет басқару жүйесі");
        m.put("lang.name",       "Қазақша");
        return m;
    }
}

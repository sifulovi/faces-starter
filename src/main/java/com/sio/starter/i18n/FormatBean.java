package com.sio.starter.i18n;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DecimalStyle;
import java.util.Locale;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Numbers, money and dates in the user's language, including Bangla digits: {@code #{fmt.money(e.salary)}}. */
@Named("fmt")
@RequestScoped
public class FormatBean {

    @Inject
    private LocaleBean localeBean;

    public String number(Number value) {
        return value == null ? "" : NumberFormat.getIntegerInstance(localeBean.getLocale()).format(value);
    }

    public String money(Number value) {
        return value == null ? "" : "৳" + number(value);
    }

    public String date(LocalDate value) {
        if (value == null) {
            return "";
        }
        Locale locale = localeBean.getLocale();
        return DateTimeFormatter.ofPattern("d MMM yyyy", locale)
                .withDecimalStyle(DecimalStyle.of(locale))
                .format(value);
    }

    /** Text for an address: "Afsana Mimi" becomes "afsana-mimi". Bangla letters stay. */
    public String slug(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{M}\\p{N}]+", "-").replaceAll("^-|-$", "");
    }

    /** A year without a thousands separator. */
    public String year(int value) {
        NumberFormat format = NumberFormat.getIntegerInstance(localeBean.getLocale());
        format.setGroupingUsed(false);
        return format.format(value);
    }
}

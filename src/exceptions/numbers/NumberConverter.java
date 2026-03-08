package exceptions.numbers;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class NumberConverter {

    private final Properties translations = new Properties();
    private final String language;

    public NumberConverter(String lang) {
        this.language = lang;
        loadTranslations();
    }

    public String numberInWords(Integer number) {
        if (number == null) {
            throw new IllegalArgumentException("Number cannot be null");
        }

        if (number < 0) {
            throw new IllegalArgumentException("Negative numbers are not supported");
        }

        if (number > 1_000_000_000) {
            throw new IllegalArgumentException("Numbers bigger than 1,000,000,000 are not supported");
        }

        return convert(number);
    }

    private void loadTranslations() {
        String filePath = String.format("src/exceptions/numbers/numbers_%s.properties", language);

        try (FileInputStream inputStream = new FileInputStream(filePath);
             InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {

            translations.load(reader);

        } catch (FileNotFoundException e) {
            throw new MissingLanguageFileException(language, e);
        } catch (IOException | IllegalArgumentException e) {
            throw new BrokenLanguageFileException(language, e);
        }
    }

    private String convert(int number) {
        String exactTranslation = translations.getProperty(String.valueOf(number));
        if (exactTranslation != null) {
            return exactTranslation;
        }

        if (number <= 10) {
            return getRequiredTranslation(String.valueOf(number));
        }

        if (number < 20) {
            return convertTeens(number);
        }

        if (number < 100) {
            return convertTens(number);
        }

        if (number < 1000) {
            return convertHundreds(number);
        }

        if (number < 1_000_000) {
            return convertLarge(number, 1_000,
                    "thousand", "thousand",
                    "thousand-before-delimiter", "thousand-after-delimiter");
        }

        if (number < 1_000_000_000) {
            return convertLarge(number, 1_000_000,
                    "million-singular", "million-plural",
                    "million-before-delimiter", "million-after-delimiter");
        }

        return convertLarge(number, 1_000_000_000,
                "billion-singular", "billion-singular",
                "billion-before-delimiter", "billion-after-delimiter");
    }

    private String convertTeens(int number) {
        int ones = number % 10;
        return convert(ones) + getRequiredTranslation("teen");
    }

    private String convertTens(int number) {
        int tens = number / 10;
        int ones = number % 10;

        String tensWord = translations.getProperty(String.valueOf(tens * 10));
        if (tensWord == null) {
            tensWord = convert(tens) + getRequiredTranslation("tens-suffix");
        }

        if (ones == 0) {
            return tensWord;
        }

        return tensWord + getRequiredTranslation("tens-after-delimiter") + convert(ones);
    }

    private String convertHundreds(int number) {
        int hundreds = number / 100;
        int remainder = number % 100;

        String result = convert(hundreds)
                + getOptionalTranslation("hundred-before-delimiter")
                + getRequiredTranslation("hundred");

        if (remainder == 0) {
            return result;
        }

        return result + getRequiredTranslation("hundred-after-delimiter") + convert(remainder);
    }

    private String convertLarge(int number,
                                int unitValue,
                                String singularKey,
                                String pluralKey,
                                String beforeDelimiterKey,
                                String afterDelimiterKey) {

        int leadingPart = number / unitValue;
        int remainder = number % unitValue;

        String unitWord = getScaleWord(leadingPart, singularKey, pluralKey);

        String result = convert(leadingPart)
                + getOptionalTranslation(beforeDelimiterKey)
                + unitWord;

        if (remainder == 0) {
            return result;
        }

        return result + getOptionalTranslation(afterDelimiterKey) + convert(remainder);
    }

    private String getScaleWord(int amount, String singularKey, String pluralKey) {
        if (amount == 1) {
            return getRequiredTranslation(singularKey);
        }

        String plural = translations.getProperty(pluralKey);
        if (plural != null) {
            return plural;
        }

        return getRequiredTranslation(singularKey);
    }

    private String getRequiredTranslation(String key) {
        String value = translations.getProperty(key);
        if (value == null) {
            throw new MissingTranslationException(key);
        }
        return value;
    }

    private String getOptionalTranslation(String key) {
        String value = translations.getProperty(key);
        return value == null ? "" : value;
    }
}



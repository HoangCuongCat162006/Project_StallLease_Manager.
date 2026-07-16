package com.stalllease.manager.common.pdf;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Small dependency-free PDF 1.4 writer for the application's printable business documents.
 * Text is transliterated to the built-in Helvetica character set so the generated file stays
 * portable across servers without relying on an operating-system font.
 */
public final class SimplePdfDocument {

    public static final float PAGE_WIDTH = 595f;
    public static final float PAGE_HEIGHT = 842f;

    private final List<Page> pages = new ArrayList<>();

    public Page addPage() {
        Page page = new Page();
        pages.add(page);
        return page;
    }

    public byte[] build() {
        if (pages.isEmpty()) {
            addPage();
        }

        int normalFontId = 3 + pages.size() * 2;
        int boldFontId = normalFontId + 1;
        List<byte[]> objects = new ArrayList<>();
        objects.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));

        StringBuilder kids = new StringBuilder();
        for (int index = 0; index < pages.size(); index++) {
            kids.append(3 + index * 2).append(" 0 R ");
        }
        objects.add(ascii("<< /Type /Pages /Kids [" + kids + "] /Count " + pages.size() + " >>"));

        for (int index = 0; index < pages.size(); index++) {
            int contentId = 4 + index * 2;
            String pageObject = "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 "
                    + number(PAGE_WIDTH) + " " + number(PAGE_HEIGHT) + "] "
                    + "/Resources << /Font << /F1 " + normalFontId + " 0 R /F2 " + boldFontId
                    + " 0 R >> >> /Contents " + contentId + " 0 R >>";
            objects.add(ascii(pageObject));

            byte[] content = ascii(pages.get(index).content.toString());
            ByteArrayOutputStream streamObject = new ByteArrayOutputStream();
            write(streamObject, ascii("<< /Length " + content.length + " >>\nstream\n"));
            write(streamObject, content);
            write(streamObject, ascii("endstream"));
            objects.add(streamObject.toByteArray());
        }

        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"));
        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>"));

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        write(pdf, ascii("%PDF-1.4\n%SLM-PDF\n"));
        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);
        for (int index = 0; index < objects.size(); index++) {
            offsets.add(pdf.size());
            write(pdf, ascii((index + 1) + " 0 obj\n"));
            write(pdf, objects.get(index));
            write(pdf, ascii("\nendobj\n"));
        }

        int xrefOffset = pdf.size();
        write(pdf, ascii("xref\n0 " + (objects.size() + 1) + "\n"));
        write(pdf, ascii("0000000000 65535 f \n"));
        for (int index = 1; index < offsets.size(); index++) {
            write(pdf, ascii(String.format(Locale.ROOT, "%010d 00000 n \n", offsets.get(index))));
        }
        write(pdf, ascii("trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\n"
                + "startxref\n" + xrefOffset + "\n%%EOF\n"));
        return pdf.toByteArray();
    }

    public static List<String> wrap(String text, int maxCharacters) {
        List<String> lines = new ArrayList<>();
        String normalized = printable(text);
        for (String paragraph : normalized.replace("\r", "").split("\n", -1)) {
            if (paragraph.isBlank()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.trim().split("\\s+")) {
                if (line.isEmpty()) {
                    line.append(word);
                } else if (line.length() + word.length() + 1 <= maxCharacters) {
                    line.append(' ').append(word);
                } else {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                }
            }
            if (!line.isEmpty()) {
                lines.add(line.toString());
            }
        }
        return lines;
    }

    public static String printable(String value) {
        if (value == null) {
            return "";
        }
        String replaced = value
                .replace("₫", " VND")
                .replace('\u00A0', ' ')
                .replace('–', '-')
                .replace('—', '-')
                .replace('•', '-')
                .replace('đ', 'd')
                .replace('Đ', 'D');
        String normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return normalized.replaceAll("[^\\x20-\\x7E\\r\\n\\t]", "?");
    }

    private static byte[] ascii(String value) {
        return value.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static void write(ByteArrayOutputStream output, byte[] bytes) {
        output.writeBytes(bytes);
    }

    private static String number(float value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    public static final class Page {

        private final StringBuilder content = new StringBuilder();

        public Page text(float x, float y, float size, boolean bold, String value) {
            return text(x, y, size, bold, value, 0.12f, 0.13f, 0.14f);
        }

        public Page text(float x, float y, float size, boolean bold, String value, float red, float green, float blue) {
            content.append("BT ")
                    .append(color(red, green, blue)).append(" rg ")
                    .append(bold ? "/F2 " : "/F1 ")
                    .append(number(size)).append(" Tf ")
                    .append(number(x)).append(' ').append(number(y)).append(" Td (")
                    .append(escape(printable(value))).append(") Tj ET\n");
            return this;
        }

        public Page fillRect(float x, float y, float width, float height, float red, float green, float blue) {
            content.append("q ").append(color(red, green, blue)).append(" rg ")
                    .append(number(x)).append(' ').append(number(y)).append(' ')
                    .append(number(width)).append(' ').append(number(height)).append(" re f Q\n");
            return this;
        }

        public Page strokeRect(float x, float y, float width, float height, float red, float green, float blue) {
            content.append("q ").append(color(red, green, blue)).append(" RG 0.80 w ")
                    .append(number(x)).append(' ').append(number(y)).append(' ')
                    .append(number(width)).append(' ').append(number(height)).append(" re S Q\n");
            return this;
        }

        public Page line(float x1, float y1, float x2, float y2, float red, float green, float blue) {
            content.append("q ").append(color(red, green, blue)).append(" RG 0.80 w ")
                    .append(number(x1)).append(' ').append(number(y1)).append(" m ")
                    .append(number(x2)).append(' ').append(number(y2)).append(" l S Q\n");
            return this;
        }

        private String color(float red, float green, float blue) {
            return number(red) + " " + number(green) + " " + number(blue);
        }

        private String escape(String value) {
            return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        }
    }
}

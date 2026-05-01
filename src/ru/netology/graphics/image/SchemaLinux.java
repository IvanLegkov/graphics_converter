package ru.netology.graphics.image;

public class SchemaLinux implements TextColorSchema {
    @Override
    public char convert(int color) {
        if (color <= 28) { return '▇'; }
        if (color <= 55) { return '●'; }
        if (color <= 83) { return '◉'; }
        if (color <= 110) { return '◍'; }
        if (color <= 138) { return '◎'; }
        if (color <= 165) { return '○'; }
        if (color <= 193) { return '☉'; }
        if (color <= 225) { return '◌'; }
        return '-';
    }
}

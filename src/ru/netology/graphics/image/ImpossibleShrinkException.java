package ru.netology.graphics.image;

public class ImpossibleShrinkException extends RuntimeException {
    public ImpossibleShrinkException(int maxWidth, int maxHeight) {
        super("Переданное изображение превышает допустимые размеры: " + maxWidth + "x" + maxHeight + " px. \n" +
                "Не удаётся обеспечить пропорционального уменьшения размеров изображения с соблюдением " +
                "выставленных параметров");
    }
}

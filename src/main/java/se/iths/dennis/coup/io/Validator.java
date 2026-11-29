package se.iths.dennis.coup.io;

import java.util.List;

public class Validator {

    public boolean isValidNumber(int number, int minValue, int maxValue) {
        return number >= minValue && number <= maxValue;
    }

    public boolean isValidNumber(List<Integer> numbers, int number) {
        return numbers.contains(number);
    }

}

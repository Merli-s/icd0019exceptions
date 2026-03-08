package exceptions.basic;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MinimumElementTests {

    @Test
    public void throwsWhenEmptyorNull() {

        assertThrows(IllegalArgumentException.class,
                () -> Code.minimumElement(new int[] {}));
        assertThrows(IllegalArgumentException.class,
                () -> Code.minimumElement(null));

    }

    @Test
    public void findsMinimumFromArrayOfNumbers() {

        assertThat(Code.minimumElement(new int[] { 1, 3 })).isEqualTo(1);

        assertThat(Code.minimumElement(new int[] { 1, 0 })).isEqualTo(0);
    }


}

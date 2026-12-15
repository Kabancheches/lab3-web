package lab.model;

import jakarta.validation.constraints.*;

public record Point(
    @Min(value = -3, message = "X должен быть не меньше −3")
    @Max(value = 5, message = "X должен быть не больше 5") int x,
    double y,
    @Min(value = 1, message = "R должен быть не меньше 1")
    @Max(value = 5, message = "R должен быть не больше 5") int r) {

  @AssertTrue(message = "Y должен быть строго между −3 и 5")
  public boolean isYValid() {
    return y > -3 && y < 5;
  }
}

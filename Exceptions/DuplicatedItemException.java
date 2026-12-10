package Exceptions;

public class DuplicatedItemException extends RuntimeException {
  public DuplicatedItemException(String message) {
    super(message);
  }
}

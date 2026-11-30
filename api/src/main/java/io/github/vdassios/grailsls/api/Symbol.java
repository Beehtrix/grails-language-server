package io.github.vdassios.grailsls.api;

/** A declaration in a document: a class or one of its members. */
public final class Symbol {
  public enum Kind {
    CLASS, INTERFACE, ENUM, METHOD, FIELD, VARIABLE
  }

  /** The name as source writes it: a class's qualified name with a nested class after a dot ({@code p.Outer.Inner}). */
  public final String name;
  /**
   * A class's binary name ({@code p.Outer$Inner}), as the class loader and the declaration index name it; for a member,
   * its name.
   */
  public final String binaryName;
  public final Kind kind;
  /**
   * Name of the enclosing class, as source writes it: a member's class, or a nested or anonymous class's outer class.
   * Null for a top-level class.
   */
  public final String container;
  public final Range range;
  /**
   * False for a class the source does not declare by name: a script's class or an anonymous class. True for every
   * other class and every member.
   */
  public final boolean named;
  /** True for a class declared private, which only code in its top-level class may name. False for a member. */
  public final boolean isPrivate;
  /**
   * True for a class that only files of its own package may import, as {@code javac} allows it: it, or a class that
   * encloses it, is not public (a {@code @PackageScope} class, a protected nested one). False for a member.
   */
  public final boolean packageOnly;

  /** A member, or a top-level class, whose binary name is its name. */
  public Symbol(String name, Kind kind, String container, Range range) {
    this(name, name, kind, container, range, true);
  }

  public Symbol(String name, String binaryName, Kind kind, String container, Range range, boolean named) {
    this(name, binaryName, kind, container, range, named, false);
  }

  public Symbol(String name, String binaryName, Kind kind, String container, Range range, boolean named, boolean isPrivate) {
    this(name, binaryName, kind, container, range, named, isPrivate, false);
  }

  public Symbol(String name, String binaryName, Kind kind, String container, Range range, boolean named, boolean isPrivate, boolean packageOnly) {
    this.name = name;
    this.binaryName = binaryName;
    this.kind = kind;
    this.container = container;
    this.range = range;
    this.named = named;
    this.isPrivate = isPrivate;
    this.packageOnly = packageOnly;
  }

  @Override
  public String toString() {
    return kind + " " + (container == null || name.startsWith(container) ? "" : container + ".") + name + " " + range;
  }
}

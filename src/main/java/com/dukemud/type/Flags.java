package com.dukemud.type;

/**
 * An immutable set of flags of one group, a typed view of a C bitvector. The structs keep the raw
 * number (so files and the wire are unchanged); accessors hand out a Flags so that flags of
 * different groups cannot be mixed.
 */
public final class Flags<F extends Enum<F> & Flag> {
  private static final Flags<?> NONE = new Flags<>(0);

  private final long bits;

  private Flags(long bits) {
    this.bits = bits;
  }

  @SuppressWarnings("unchecked")
  public static <F extends Enum<F> & Flag> Flags<F> none() {
    return (Flags<F>) NONE;
  }

  /** The flags for a raw bitvector, for files, the wire and the world loaders. */
  public static <F extends Enum<F> & Flag> Flags<F> fromBits(long bits) {
    return new Flags<>(bits);
  }

  @SafeVarargs
  public static <F extends Enum<F> & Flag> Flags<F> of(F... flags) {
    return new Flags<F>(0).with(flags);
  }

  public boolean has(F flag) {
    return (bits & flag.mask()) != 0;
  }

  /** True if any of the flags is set (the C test IS_SET(word, A | B)). */
  @SafeVarargs
  public final boolean hasAny(F... flags) {
    return (bits & maskOf(flags)) != 0;
  }

  @SafeVarargs
  public final Flags<F> with(F... flags) {
    return new Flags<>(bits | maskOf(flags));
  }

  @SafeVarargs
  public final Flags<F> without(F... flags) {
    return new Flags<>(bits & ~maskOf(flags));
  }

  /** The union of both sets. */
  public Flags<F> with(Flags<F> other) {
    return new Flags<>(bits | other.bits);
  }

  /** This set minus the flags of the other. */
  public Flags<F> without(Flags<F> other) {
    return new Flags<>(bits & ~other.bits);
  }

  /** True if the two sets have any flag in common. */
  public boolean intersects(Flags<F> other) {
    return (bits & other.bits) != 0;
  }

  public boolean isEmpty() {
    return bits == 0;
  }

  public Flags<F> toggled(F flag) {
    return new Flags<>(bits ^ flag.mask());
  }

  /** The raw bitvector. */
  public long bits() {
    return bits;
  }

  private static <F extends Flag> long maskOf(F[] flags) {
    long m = 0;
    for (F f : flags) {
      m |= f.mask();
    }
    return m;
  }

  @Override
  public boolean equals(Object o) {
    return o instanceof Flags<?> f && f.bits == bits;
  }

  @Override
  public int hashCode() {
    return Long.hashCode(bits);
  }

  @Override
  public String toString() {
    return "Flags[" + bits + "]";
  }
}

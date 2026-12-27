package com.simibubi.create.foundation.lib.data;

import java.util.Comparator;

public class IntAttached<V> {

	private int first;
	private final V value;

	protected IntAttached(int first, V value) {
		this.first = first;
		this.value = value;
	}

	public static <V> IntAttached<V> with(int number, V value) {
		return new IntAttached<>(number, value);
	}

	public static <V> IntAttached<V> withZero(V value) {
		return new IntAttached<>(0, value);
	}

	public int getFirst() {
		return first;
	}

	public V getSecond() {
		return value;
	}

	public static Comparator<? super IntAttached<?>> comparator() {
		return (i1, i2) -> Integer.compare(i2.getFirst(), i1.getFirst());
	}

	public V getValue() {
		return value;
	}

	public void setFirst(int first) {
		this.first = first;
	}

	public void increment() {
		first++;
	}

	public void decrement() {
		first--;
	}

	public boolean isZero() {
		return first == 0;
	}

	public boolean isOrBelowZero() {
		return first <= 0;
	}

}

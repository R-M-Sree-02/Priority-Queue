package Project_1;

import java.util.Arrays;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class PriorityQueue<E> implements Iterable<E> {

	private Object[] queueArray;
	private int size = 0, modCount = 0;
	private final boolean isMinHeap;
	private final Comparator<? super E> comparator;
	private static final int DEFAULT_CAPACITY = 10;

	// ------------------- Constructors -------------------
	public PriorityQueue() {
		this(DEFAULT_CAPACITY, null, true);
	}

	public PriorityQueue(int capacity) {
		this(capacity, null, true);
	}

	public PriorityQueue(boolean isMinHeap) {
		this(DEFAULT_CAPACITY, null, isMinHeap);
	}

	public PriorityQueue(Comparator<? super E> comparator) {
		this(DEFAULT_CAPACITY, comparator, true);
	}

	public PriorityQueue(int capacity, Comparator<? super E> comparator, boolean isMinHeap) {
		if (capacity < 1)
			throw new IllegalArgumentException("Capacity must be atleast 1");

		this.queueArray = new Object[capacity];
		this.comparator = comparator;
		this.isMinHeap = isMinHeap;
	}

	// ------------------- Add Element -------------------
	public void add(E element) {
		if (element == null)
			throw new NullPointerException("Null elements not allowed");

		if (size == queueArray.length)
			grow();

		queueArray[size] = element;
		shiftUp(size);
		size++;
		modCount++;
	}

	@SuppressWarnings("unchecked")
	public void addAll(E... items) {
		for (E e : items)
			add(e);
	}

	// ------------------- get first element -------------------
	@SuppressWarnings("unchecked")
	public E first() {
		return size == 0 ? null : (E) queueArray[0];
	}

	// ------------------- Poll First -------------------
	public E poll() {
		int pollIndex = 0;
		if (size == pollIndex)
			return null;

		E firstEle = first();
		size--;
		queueArray[pollIndex] = queueArray[size];
		queueArray[size] = null;

		if (size > pollIndex)
			shiftDown(pollIndex);

		modCount++;
		return firstEle;
	}

	// ------------------- Contains -------------------
	public boolean contains(E element) {
		if (element == null)
			throw new NullPointerException("Null elements not allowed");

		for (int i = 0; i < size; i++)
			if (queueArray[i].equals(element))
				return true;
		return false;
	}

	// ------------------- Remove -------------------
	public boolean remove(E element) {
		if (element == null)
			throw new NullPointerException("Null elements not allowed");

		for (int i = 0; i < size; i++) {
			if (queueArray[i].equals(element)) {
				size--;
				queueArray[i] = queueArray[size];
				queueArray[size] = null;

				shiftDown(i);
				shiftUp(i);

				modCount++;
				return true;
			}
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	public boolean removeIf(Predicate<E> condition) {

		if (condition == null)
			throw new NullPointerException("Condition must not be null");

		boolean removed = false;
		int i = 0;
		while (i < size) {
			if (condition.test((E) queueArray[i])) {
				size--;
				queueArray[i] = queueArray[size];
				queueArray[size] = null;

				if (i < size) {
					shiftDown(i);
					shiftUp(i);
				}
				removed = true;
			} else
				i++;

		}
		return removed;
	}

	public boolean removeAt(int index) {
		if (index < 0 || index >= size)
			throw new NullPointerException("Null elements not allowed");
		size--;
		queueArray[index] = queueArray[size];
		queueArray[size] = null;

		shiftDown(index);
		shiftUp(index);

		modCount++;
		return true;
	}

	// ------------------- Array Methods -------------------
	public Object[] toArray() {
		return Arrays.copyOf(queueArray, size);
	}

	@SuppressWarnings("unchecked")
	public E[] toArray(E[] arr) {
		return (E[]) Arrays.copyOf(queueArray, size, arr.getClass());
	}

	// ------------------- Empty the array -------------------
	public void clear() {
		Arrays.fill(queueArray, 0, size, null);
		size = 0;
		modCount++;
	}

	// ------------------- get size -------------------
	public int size() {
		return size;
	}

	// ------------------- is empty -------------------
	public boolean isEmpty() {
		return size == 0;
	}

	// ------------------- Set Size -------------------
	public void growTo(int sizeToSet) {
		if (sizeToSet < size)
			throw new IllegalArgumentException();

		queueArray = Arrays.copyOf(queueArray, sizeToSet);
	}

	//------------------- Trim to the Size -------------------
	public void trimToSize() {
		queueArray = Arrays.copyOf(queueArray, size);
	}

	// ------------------- Iterator -------------------
	@Override
	public Iterator<E> iterator() {
		return new Itr();
	}

	private final class Itr implements Iterator<E> {
		private int cursor = 0, lastRet = -1, expectedModCount = modCount;

		@Override
		public boolean hasNext() {
			return cursor < size;
		}

		@SuppressWarnings("unchecked")
		@Override
		public E next() {
			checkForComodification();

			if (cursor >= size)
				throw new NoSuchElementException();

			lastRet = cursor;
			return (E) queueArray[cursor++];
		}

		@Override
		public void remove() {
			if (lastRet < 0)
				throw new IllegalStateException();

			checkForComodification();

			Object temp = queueArray[--size];

			queueArray[size] = null;

			if (lastRet != size) {
				queueArray[lastRet] = temp;

				shiftDown(lastRet);
				shiftUp(lastRet);
			}

			modCount++;
			expectedModCount = modCount;

			cursor = lastRet;
			lastRet = -1;
		}

		private void checkForComodification() {
			if (modCount != expectedModCount)
				throw new ConcurrentModificationException();
		}

		@Override
		@SuppressWarnings("unchecked")
		public void forEachRemaining(Consumer<? super E> action) {
			if (action == null)
				throw new NullPointerException();

			Object[] es = queueArray;
			int i = cursor;

			checkForComodification();

			while (i < size) {
				E e = (E) es[i];
				action.accept(e);
				i++;
			}

			lastRet = cursor = i;

			if (modCount != expectedModCount)
				checkForComodification();
		}

	}

	// ------------------- Heap Helpers -------------------
	private void grow() {
		int newSize = queueArray.length * 2;
		queueArray = Arrays.copyOf(queueArray, newSize);
	}

	@SuppressWarnings("unchecked")
	private int compare(E e1, E e2) {
		int result;

		if (comparator != null)
			result = comparator.compare(e1, e2);
		else
			result = ((Comparable<? super E>) e1).compareTo(e2);

		return isMinHeap ? result : -result;
	}

	// ----------------- note --->>
	// 1. ">>>" is used to divide two numbers
	// 2. "<<" is used to Multiply two numbers

	@SuppressWarnings("unchecked")
	private void shiftUp(int index) {
		E value = (E) queueArray[index];
		while (index > 0) {
			int parent = (index - 1) >>> 1;
			E parentValue = (E) queueArray[parent];

			if (compare(value, parentValue) >= 0)
				break;

			queueArray[index] = parentValue;
			index = parent;
		}
		queueArray[index] = value;
	}

	@SuppressWarnings("unchecked")
	private void shiftDown(int index) {
		E value = (E) queueArray[index];
		int half = size >>> 1;

		while (index < half) {
			int left = (index << 1) + 1, right = left + 1, temp = left;

			if (right < size && compare((E) queueArray[left], (E) queueArray[right]) > 0)
				temp = right;

			if (compare(value, (E) queueArray[temp]) < 1)
				break;

			queueArray[index] = queueArray[temp];
			index = temp;
		}

		queueArray[index] = value;
	}

	@Override
	public String toString() {
		return Arrays.toString(this.toArray());
	}
}

// --------------------------------------------------------------------------
// pending 
//

///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///
///

// ------------------------------ failed -------------------------------------------
//// ------------------- Contains -------------------
//public int contains(E toFind) {
//	if (toFind == null) {
//		throw new NullPointerException("Condition must not be null");
//	}
//
//	int found = -1;
//	if (size == 0)
//		return found;
//
//	for (int i = 0; i < size; i++) {
//		if (queueArray[i].equals(toFind))
//			found = i;
//	}
//	return found;
//}

//@SuppressWarnings("unchecked")
//public <T> T[] toArray(Class<T> type) {
//
//	T[] arr = (T[]) Array.newInstance(type, size);
//
//	// ---------------------- Convert to String ----------------------
//	if (type == String.class) {
//		for (int i = 0; i < size; i++) {
//			arr[i] = (T) String.valueOf(queueArray[i]);
//		}
//		return arr;
//	}
//
//	// ---------------------- original type ----------------------
//	String elementType = queueArray.getClass().getName(), givenType = type.getName();
//	if (type.equals(givenType)) {
//		for (int i = 0; i < size; i++) {
//			arr[i] = (T) queueArray[i];
//		}
//		return arr;
//	}
//	// ---------------------- incorrect type ----------------------
//	else
//		throw new IllegalArgumentException("Cannot convert elements from " + elementType + " to " + givenType);
//}

//@SuppressWarnings("unchecked")
//public E[] toArray(E[] type) {
////	E[] arr = (E[]) Array.newInstance(type, size);
////	E[] arr = (E[]) Arrays.copyOf(queueArray, size);
//
////	System.out.println(/);
////	for (int i = 0; i < size; i++)
////		arr[i] = (E) queueArray[i];
//
//	return (E[]) Arrays.copyOf(queueArray, size);
//}

// ------------------------------------- old ---------------------------------------------------------
//// ------------------- Last Element -------------------
//@SuppressWarnings("unchecked")
//public E last() {
//	return size == 0 ? null : (E) queueArray[size - 1];
//}
//
//// ------------------- Get Element -------------------
//@SuppressWarnings("unchecked")
//public E get(int index) {
//	return (E) queueArray[index];
//}
//// ------------------- Poll Last Element -------------------
//	public E pollLast() {
//		if (size == 0)
//			return null;
//		E last = last();
//
//		size--;
//		queueArray[size] = null;
//		return last;
//	}
//
//	// ------------------- Remove Element -------------------
//	public boolean remove(E element) {
//		if (element == null) {
//			throw new NullPointerException("Null elements not allowed");
//		}
//
//		for (int i = 0; i < size; i++) {
//			if (queueArray[i].equals(element)) {
//				size--;
//				queueArray[i] = queueArray[size];
//				queueArray[size] = null;
//
//				if (i < size) {
//					shiftDown(i);
//					shiftUp(i);
//				}
//				return true;
//			}
//		}
//		return false;
//	}
//
//	@SuppressWarnings("unchecked")
//	public boolean removeIf(Predicate<E> condition) {
//
//		if (condition == null)
//			throw new NullPointerException("Condition must not be null");
//
//		boolean removed = false;
//		if (size == 0) {
//			System.out.println("Array is empty");
//			return removed;
//		}
//
//		int i = 0;
//		while (i < size) {
//			if (condition.test((E) queueArray[i])) {
//				size--;
//				queueArray[i] = queueArray[size];
//				queueArray[size] = null;
//
//				if (i < size) {
//					shiftDown(i);
//					shiftUp(i);
//				}
//				removed = true;
//			} else
//				i++;
//
//		}
//		return removed;
//	}

//
//	public int length() {
//		return queueArray.length;
//	}
//
//	// ------------------- Check Empty -------------------
//	public boolean isEmpty() {
//		return (size == 0) ? true : false;
//	}
//	
////	// ------------------- Set Size -------------------
////	public void growTo(int sizeToSet) {
////		if (sizeToSet < size)
////			throw new IllegalArgumentException("Size must be greater than the current size.");
////
////		if (sizeToSet > Integer.MAX_VALUE)
////			throw new ArithmeticException("Size must be lessthan safe integer");
////
////		queueArray = Arrays.copyOf(queueArray, sizeToSet);
////	}
//
////
////// ------------------- Trim to the Size -------------------
////public void trimToSize() {
////	queueArray = Arrays.copyOf(queueArray, size);
////}
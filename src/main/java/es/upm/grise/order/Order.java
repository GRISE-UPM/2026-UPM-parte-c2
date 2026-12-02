package es.upm.grise.order;

import java.util.ArrayList;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

public class Order {

	private ArrayList<Item> items;
	private Status status;

	/*
	 * Constructor
	 */

	public Order() {
		this.items = new ArrayList<>();
		this.status = null;
	}

	/*
	 * Method to code/test
	 */

	public void addItem(Item item) throws CannotAddItemsToPlacedOrderException, IncorrectItemException {
		if (this.status == Status.PLACED) {
			throw new CannotAddItemsToPlacedOrderException();
		}

		if (!(item.getPrice() >= 0)) {
			throw new IncorrectItemException();
		}

		if (item.getQuantity() <= 0) {
			throw new IncorrectItemException();
		}

		Item existingItem = findItem(item);
		if (existingItem != null) {
			existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
			if (item.getPrice() > existingItem.getPrice()) {
				existingItem.setPrice(item.getPrice());
			}
			return;
		}

		this.items.add(item);
		if (this.items.size() == 1) {
			this.status = Status.UNCONFIRMED;
		}
	}

	/*
	 * Method to code/test
	 */

	public void removeItem(Item item) throws NonExistingItemException {
		Item existingItem = findItem(item);
		if (existingItem == null) {
			throw new NonExistingItemException();
		}

		this.items.remove(existingItem);
		if (this.items.isEmpty()) {
			this.status = null;
		}
	}

	private Item findItem(Item item) {
		if (item == null) {
			return null;
		}
		for (Item existingItem : this.items) {
			if (isSameItem(existingItem, item)) {
				return existingItem;
			}
		}
		return null;
	}

	private boolean isSameItem(Item existingItem, Item item) {
		if (existingItem == item) {
			return true;
		}
		if (existingItem.getProduct() != null && item.getProduct() != null) {
			return existingItem.getProduct().getId() == item.getProduct().getId();
		}
		return existingItem.equals(item);
	}

	/*
	 * Others getters and setters
	 */

	public ArrayList<Item> getItems() {
		return items;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

}

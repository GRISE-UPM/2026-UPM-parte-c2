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
		this.items = new ArrayList<Item>();
		this.status = null;
	}

	/*
	 * Adds an item to the order. An item with the same product (same id) is
	 * merged into the existing one: its quantity is added and the highest price is kept.
	 */

	public void addItem(Item item) throws CannotAddItemsToPlacedOrderException, IncorrectItemException {
		if (status == Status.PLACED) {
			throw new CannotAddItemsToPlacedOrderException();
		}
		if (item.getPrice() < 0) {
			throw new IncorrectItemException();
		}
		if (item.getQuantity() <= 0) {
			throw new IncorrectItemException();
		}

		Item existing = findItem(item);
		if (existing != null) {
			existing.setQuantity(existing.getQuantity() + item.getQuantity());
			if (item.getPrice() > existing.getPrice()) {
				existing.setPrice(item.getPrice());
			}
		} else {
			items.add(item);
		}
		status = Status.UNCONFIRMED;
	}

	/*
	 * Removes an item from the order. If no items remain, the status becomes null.
	 */

	public void removeItem(Item item) throws NonExistingItemException {
		Item existing = findItem(item);
		if (existing == null) {
			throw new NonExistingItemException();
		}
		items.remove(existing);
		if (items.isEmpty()) {
			status = null;
		}
	}

	/*
	 * Returns the item in the order with the same product id, or null
	 */

	private Item findItem(Item item) {
		for (Item current : items) {
			if (current.getProduct().getId() == item.getProduct().getId()) {
				return current;
			}
		}
		return null;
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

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

	public void addItem(Item item) throws IncorrectItemException, CannotAddItemsToPlacedOrderException {

		if (status == Status.PLACED) {
			throw new CannotAddItemsToPlacedOrderException();
		}

		if (item.getPrice() < 0) {
			throw new IncorrectItemException();
		}

		if (item.getQuantity() <= 0) {
			throw new IncorrectItemException();
		}

		Item existing = findByProductId(item);

		if (existing != null) {
			// Same product already in the order: accumulate quantity and keep the highest price
			existing.setQuantity(existing.getQuantity() + item.getQuantity());
			if (item.getPrice() > existing.getPrice()) {
				existing.setPrice(item.getPrice());
			}
		} else {
			items.add(item);
		}

		if (status == null) {
			status = Status.UNCONFIRMED;
		}
	}

	/*
	 * Method to code/test
	 */

	public void removeItem(Item item) throws NonExistingItemException {

		Item existing = findByProductId(item);

		if (existing == null) {
			throw new NonExistingItemException();
		}

		items.remove(existing);

		if (items.isEmpty()) {
			status = null;
		}
	}

	/*
	 * Looks for an item of the same product (same product id) in the order
	 */

	private Item findByProductId(Item item) {
		long productId = item.getProduct().getId();
		for (Item current : items) {
			if (current.getProduct().getId() == productId) {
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

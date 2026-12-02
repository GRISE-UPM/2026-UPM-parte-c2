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

		// Same product (same id): merge into the existing item
		for (Item existing : items) {
			if (existing.getProduct().getId() == item.getProduct().getId()) {
				existing.setQuantity(existing.getQuantity() + item.getQuantity());
				if (item.getPrice() > existing.getPrice()) {
					existing.setPrice(item.getPrice());
				}
				return;
			}
		}

		items.add(item);
		status = Status.UNCONFIRMED;
	}

	/*
	 * Method to code/test
	 */

	public void removeItem(Item item) throws NonExistingItemException {

		Item toRemove = null;
		for (Item existing : items) {
			if (existing.getProduct().getId() == item.getProduct().getId()) {
				toRemove = existing;
				break;
			}
		}

		if (toRemove == null) {
			throw new NonExistingItemException();
		}

		items.remove(toRemove);

		if (items.isEmpty()) {
			status = null;
		}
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
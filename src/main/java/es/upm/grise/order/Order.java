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
		items = new ArrayList<>();
		status = null;
	}

	/*
	 * Method to code/test
	 */

	public void addItem(Item item) throws CannotAddItemsToPlacedOrderException, IncorrectItemException {
		if (status == Status.PLACED) {
			throw new CannotAddItemsToPlacedOrderException();
		}
		if (!(item.getPrice() >= 0) || item.getQuantity() <= 0) {
			throw new IncorrectItemException();
		}

		for (Item existingItem : items) {
			if (existingItem.getProduct().getId() == item.getProduct().getId()) {
				existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
				if (item.getPrice() > existingItem.getPrice()) {
					existingItem.setPrice(item.getPrice());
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
		if (!items.remove(item)) {
			throw new NonExistingItemException();
		}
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

package es.upm.grise.order;

import java.util.ArrayList;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

public class Order {

	private final ArrayList<Item> items;
	private Status status;

	/*
	 * Constructor
	 */

	public Order() {
		items = new ArrayList<>();
	}

	/*
	 * Method to code/test
	 */

	public void addItem(Item item)
			throws CannotAddItemsToPlacedOrderException, IncorrectItemException {
		if (status == Status.PLACED) {
			throw new CannotAddItemsToPlacedOrderException();
		}

		double price = item.getPrice();
		int quantity = item.getQuantity();
		if (Double.isNaN(price) || price < 0 || quantity <= 0) {
			throw new IncorrectItemException();
		}

		int index = findItemIndex(item);
		if (index >= 0) {
			Item existing = items.get(index);
			existing.setQuantity(existing.getQuantity() + quantity);
			if (price > existing.getPrice()) {
				existing.setPrice(price);
			}
			return;
		}

		items.add(item);
		if (items.size() == 1) {
			status = Status.UNCONFIRMED;
		}
	}

	/*
	 * Method to code/test
	 */

	public void removeItem(Item item) throws NonExistingItemException {
		int index = findItemIndex(item);
		if (index < 0) {
			throw new NonExistingItemException();
		}

		items.remove(index);
		if (items.isEmpty()) {
			status = null;
		}
	}

	private int findItemIndex(Item item) {
		long productId = item.getProduct().getId();
		for (int index = 0; index < items.size(); index++) {
			if (items.get(index).getProduct().getId() == productId) {
				return index;
			}
		}
		return -1;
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

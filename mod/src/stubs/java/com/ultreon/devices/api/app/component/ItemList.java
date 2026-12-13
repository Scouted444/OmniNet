package com.ultreon.devices.api.app.component;

import com.ultreon.devices.api.app.Component;
import com.ultreon.devices.api.app.listener.ItemClickListener;

import java.util.List;

/** Stub (Devices Mod). */
public class ItemList<E> extends Component {
    public ItemList(int left, int top, int width, int visibleItems) {
        super(left, top);
    }

    public void setItemClickListener(ItemClickListener<E> listener) {
    }

    public void addItem(E e) {
    }

    public E removeItem(int index) {
        return null;
    }

    public E getSelectedItem() {
        return null;
    }

    public int getSelectedIndex() {
        return -1;
    }

    public void setSelectedIndex(int index) {
    }

    public List<E> getItems() {
        return null;
    }

    public void setItems(List<E> items) {
    }

    public void removeAll() {
    }
}

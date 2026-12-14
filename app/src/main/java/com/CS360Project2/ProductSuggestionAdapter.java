package com.CS360Project2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductSuggestionAdapter extends BaseAdapter implements Filterable {

    private static final int MAX_SUGGESTIONS = 8;

    private final LayoutInflater inflater;
    private List<ProductSuggestion> suggestions = new ArrayList<>();

    // Written on the main thread, read on the filter thread; the trie itself is immutable
    private volatile ProductNameTrie trie;

    public ProductSuggestionAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void setTrie(ProductNameTrie trie) {
        this.trie = trie;
    }

    @Override public int getCount() { return suggestions.size(); }
    @Override public ProductSuggestion getItem(int position) { return suggestions.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TextView view = (TextView) (convertView != null
                ? convertView
                : inflater.inflate(android.R.layout.simple_dropdown_item_1line, parent, false));
        view.setText(getItem(position).getDisplayText());
        return view;
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                ProductNameTrie current = trie;
                List<ProductSuggestion> found = (current == null || constraint == null)
                        ? Collections.emptyList()
                        : current.search(constraint.toString(), MAX_SUGGESTIONS);

                FilterResults results = new FilterResults();
                results.values = found;
                results.count = found.size();
                return results;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void publishResults(CharSequence constraint, FilterResults results) {
                suggestions = (List<ProductSuggestion>) results.values;
                if (results.count > 0) notifyDataSetChanged();
                else notifyDataSetInvalidated();
            }

            // What gets written into the text field when a suggestion is picked
            @Override
            public CharSequence convertResultToString(Object resultValue) {
                return ((ProductSuggestion) resultValue).getName();
            }
        };
    }
}
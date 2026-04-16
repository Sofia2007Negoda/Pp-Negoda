package ru.negoda.bookdepository;

import android.os.Bundle;
import androidx.fragment.app.Fragment;

public class BookListActivity extends SingleFragmentActivity {

    @Override
    protected Fragment createFragment() {
        return new BookListFragment();
    }
}
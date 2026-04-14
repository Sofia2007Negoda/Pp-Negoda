package ru.negoda.bookdepository;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class BookListFragment extends Fragment {

    private RecyclerView mBookRecyclerView;
    private BookAdapter mAdapter;
    private TextView mEmptyView;  // Добавьте переменную

    // переменная для подзаголовка
    private boolean mSubtitleVisible = false;

    // Шаг 6: включение меню во фрагменте
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_list, container, false);
        mBookRecyclerView = view.findViewById(R.id.book_recycler_view);
        mBookRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        mEmptyView = view.findViewById(R.id.empty_view);  // В onCreateView добавьте
        updateUI();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    // создание меню и переключение текста подзаголовка
    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_book_list, menu);

        // переключение текста для подзаголовка
        MenuItem subtitleItem = menu.findItem(R.id.menu_item_show_subtitle);
        if (subtitleItem != null) {
            if (mSubtitleVisible) {
                subtitleItem.setTitle(R.string.hide_subtitle);
            } else {
                subtitleItem.setTitle(R.string.show_subtitle);
            }
        }
    }

    // Шаг 8 и 13: обработка выбора пунктов меню
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menu_item_new_book) {
            Book book = new Book();
            BookLab.get(getActivity()).addBook(book);
            Intent intent = BookPagerActivity.newIntent(getActivity(), book.getId());
            startActivity(intent);
            return true;
        } else if (itemId == R.id.menu_item_show_subtitle) {
            mSubtitleVisible = !mSubtitleVisible;
            getActivity().invalidateOptionsMenu();
            updateSubtitle();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Шаг 10: метод обновления подзаголовка
    private void updateSubtitle() {
        BookLab bookLab = BookLab.get(getActivity());
        int bookCount = bookLab.getBooks().size();
        String subtitle = getString(R.string.subtitle_format, bookCount);
        if (!mSubtitleVisible) {
            subtitle = null;
        }
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setSubtitle(subtitle);
        }
    }

    // Обновление списка и подзаголовка (с пустым представлением)
    private void updateUI() {
        BookLab bookLab = BookLab.get(getActivity());
        List<Book> books = bookLab.getBooks();

        if (books.isEmpty()) {
            // Если список пуст, показываем сообщение, скрываем RecyclerView
            mBookRecyclerView.setVisibility(View.GONE);
            mEmptyView.setVisibility(View.VISIBLE);
        } else {
            // Если есть книги, показываем RecyclerView, скрываем сообщение
            mBookRecyclerView.setVisibility(View.VISIBLE);
            mEmptyView.setVisibility(View.GONE);

            if (mAdapter == null) {
                mAdapter = new BookAdapter(books);
                mBookRecyclerView.setAdapter(mAdapter);
            } else {
                mAdapter.setBooks(books);
            }
        }
        updateSubtitle();
    }

    // ============= ВНУТРЕННИЙ КЛАСС BookHolder =============
    private class BookHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private Book mBook;
        private TextView mTitleTextView;
        private TextView mDateTextView;
        private CheckBox mReadedCheckBox;

        public BookHolder(LayoutInflater inflater, ViewGroup parent) {
            super(inflater.inflate(R.layout.list_item_book, parent, false));
            mTitleTextView = itemView.findViewById(R.id.list_item_book_title_text_view);
            mDateTextView = itemView.findViewById(R.id.list_item_book_date_text_view);
            mReadedCheckBox = itemView.findViewById(R.id.list_item_book_readed_check_box);
            itemView.setOnClickListener(this);
        }

        public void bind(Book book) {
            mBook = book;
            mTitleTextView.setText(mBook.getTitle());
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            mDateTextView.setText(sdf.format(mBook.getDate()));
            mReadedCheckBox.setChecked(mBook.isReaded());
        }

        @Override
        public void onClick(View v) {
            Intent intent = BookPagerActivity.newIntent(getActivity(), mBook.getId());
            startActivity(intent);
        }
    }

    // ============= ВНУТРЕННИЙ КЛАСС BookAdapter =============
    private class BookAdapter extends RecyclerView.Adapter<BookHolder> {
        private List<Book> mBooks;

        public BookAdapter(List<Book> books) {
            mBooks = books;
        }

        // метод для обновления списка книг в адаптере
        public void setBooks(List<Book> books) {
            mBooks = books;
            notifyDataSetChanged();
        }

        @Override
        public BookHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(getActivity());
            return new BookHolder(inflater, parent);
        }

        @Override
        public void onBindViewHolder(BookHolder holder, int position) {
            holder.bind(mBooks.get(position));
        }

        @Override
        public int getItemCount() {
            return mBooks.size();
        }
    }
}
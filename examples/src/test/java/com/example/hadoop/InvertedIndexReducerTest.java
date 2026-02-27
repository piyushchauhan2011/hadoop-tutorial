package com.example.hadoop;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.List;
import org.apache.hadoop.io.Text;
import org.junit.jupiter.api.Test;

class InvertedIndexReducerTest {
  @Test
  void reducerDeduplicatesAndSortsDocuments() throws Exception {
    InvertedIndex.IndexReducer reducer = new InvertedIndex.IndexReducer();
    @SuppressWarnings("unchecked")
    InvertedIndex.IndexReducer.Context context = mock(InvertedIndex.IndexReducer.Context.class);

    reducer.reduce(
        new Text("hadoop"),
        List.of(new Text("b.txt"), new Text("a.txt"), new Text("b.txt")),
        context);

    verify(context).write(new Text("hadoop"), new Text("a.txt,b.txt"));
  }
}

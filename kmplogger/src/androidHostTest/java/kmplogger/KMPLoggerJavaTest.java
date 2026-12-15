package kmplogger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Test;

public class KMPLoggerJavaTest {
  private static final class RecordingTree extends KMPLogger.Tree {
    final List<String> lines = new ArrayList<>();

    @Override
    protected void log(int priority, String tag, String message, Throwable t) {
      lines.add(priority + ":" + tag + ":" + message);
    }
  }

  @After
  public void tearDown() {
    KMPLogger.uprootAll();
  }

  @Test
  public void plantAndLogWithLambda() {
    RecordingTree tree = new RecordingTree();
    KMPLogger.plant(tree);

    KMPLogger.info("Net", null, () -> "connected");

    assertEquals(1, KMPLogger.getTreeCount());
    assertEquals(1, tree.lines.size());
    assertEquals(Priority.INFO + ":Net:connected", tree.lines.get(0));
  }

  @Test
  public void nullTagIsAllowed() {
    RecordingTree tree = new RecordingTree();
    KMPLogger.plant(tree);

    KMPLogger.debug(null, null, () -> "no tag");
    KMPLogger.warn("Net", null, () -> "tagged");

    assertEquals(Priority.DEBUG + ":null:no tag", tree.lines.get(0));
    assertEquals(Priority.WARN + ":Net:tagged", tree.lines.get(1));
  }

  @Test
  public void formattedMessagesTakeVarargs() {
    RecordingTree tree = new RecordingTree();
    KMPLogger.plant(tree);

    KMPLogger.error("Net", null, "%s failed %d times", "sync", 3);

    assertEquals(Priority.ERROR + ":Net:sync failed 3 times", tree.lines.get(0));
  }

  @Test
  public void uprootRemovesTree() {
    RecordingTree tree = new RecordingTree();
    KMPLogger.plant(tree);
    KMPLogger.uproot(tree);

    assertEquals(0, KMPLogger.getTreeCount());
    assertTrue(KMPLogger.forest().isEmpty());
  }

  @Test(expected = IllegalArgumentException.class)
  public void plantingTheFacadeIsRejected() {
    KMPLogger.plant(KMPLogger.asTree());
  }
}

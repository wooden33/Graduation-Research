package org.jsoup.select;


import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.NodeFilter;
import org.jsoup.select.NodeFilter.FilterResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NodeTraversorTest {


    @Test
    public void testTraverseSingleNodeInstance() {
        Element el = new Element("div");
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + depth);
            }
        };
        new NodeTraversor(visitor).traverse(el);
        assertEquals(Arrays.asList("head:0", "tail:0"), events);
    }


    @Test
    public void testTraverseNestedTree() {
        Element root = new Element("div");
        Element child = new Element("p");
        Element grandchild = new Element("span");
        root.appendChild(child);
        child.appendChild(grandchild);
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList(
            "head:div:0",
            "head:p:1",
            "head:span:2",
            "tail:span:2",
            "tail:p:1",
            "tail:div:0"), events);
    }


    @Test
    public void testTraverseSiblings() {
        Element root = new Element("div");
        Element a = new Element("a");
        Element b = new Element("b");
        root.appendChild(a);
        root.appendChild(b);
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList(
            "head:div:0",
            "head:a:1",
            "tail:a:1",
            "head:b:1",
            "tail:b:1",
            "tail:div:0"), events);
    }


    @Test
    public void testTraverseElements() {
        Element a = new Element("a");
        Element b = new Element("b");
        Elements elements = new Elements(a, b);
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName());
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName());
            }
        };
        NodeTraversor.traverse(visitor, elements);
        assertEquals(Arrays.asList("head:a", "tail:a", "head:b", "tail:b"), events);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testTraverseElementsNullVisitor() {
        NodeTraversor.traverse((NodeVisitor) null, new Elements(new Element("a")));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testTraverseElementsNullElements() {
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {}
            @Override
            public void tail(Node node, int depth) {}
        };
        NodeTraversor.traverse(visitor, (Elements) null);
    }


    @Test
    public void testFilterStopAtRoot() {
        Element root = new Element("div");
        root.appendChild(new Element("p"));
        final List<String> events = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                events.add("head:" + node.nodeName());
                return FilterResult.STOP;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                events.add("tail:" + node.nodeName());
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.STOP, result);
        assertEquals(Arrays.asList("head:div"), events);
    }


    @Test
    public void testFilterContinue() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        final List<String> events = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertEquals(Arrays.asList(
            "head:div:0",
            "head:p:1",
            "tail:p:1",
            "tail:div:0"), events);
    }


    @Test
    public void testFilterSkipChildren() {
        Element root = new Element("div");
        root.appendChild(new Element("p"));
        final List<String> events = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                events.add("head:" + node.nodeName());
                return FilterResult.SKIP_CHILDREN;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                events.add("tail:" + node.nodeName());
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertEquals(Arrays.asList("head:div", "tail:div"), events);
    }


    @Test
    public void testFilterRemoveChild() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                if (node.nodeName().equals("p"))
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, root);
        assertEquals(0, root.childNodeSize());
    }


    @Test
    public void testFilterStopFromTail() {
        Element root = new Element("div");
        root.appendChild(new Element("p"));
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.STOP;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.STOP, result);
    }


    @Test
    public void testFilterElementsStopsOnStop() {
        Element a = new Element("a");
        Element b = new Element("b");
        Elements elements = new Elements(a, b);
        final List<String> visited = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                visited.add(node.nodeName());
                return FilterResult.STOP;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, elements);
        assertEquals(Arrays.asList("a"), visited);
    }


    @Test(expected = IllegalArgumentException.class)
    public void testFilterElementsNullFilter() {
        NodeTraversor.filter((NodeFilter) null, new Elements(new Element("a")));
    }


    @Test(expected = IllegalArgumentException.class)
    public void testFilterElementsNullElements() {
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, (Elements) null);
    }


    @Test
    public void testFilterRemoveWithSibling() {
        Element root = new Element("div");
        Element a = new Element("a");
        Element b = new Element("b");
        root.appendChild(a);
        root.appendChild(b);
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                if (node.nodeName().equals("a"))
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, root);
        assertEquals(1, root.childNodeSize());
        assertEquals("b", root.childNode(0).nodeName());
    }


    @Test
    public void testFilterRemoveLeafNoSibling() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                if (node.nodeName().equals("p"))
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, root);
        assertEquals(0, root.childNodeSize());
    }


    @Test
    public void testFilterRemoveNodeWithSiblingContinues() {
        Element root = new Element("div");
        Element a = new Element("a");
        Element b = new Element("b");
        root.appendChild(a);
        root.appendChild(b);
        final List<String> heads = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                heads.add(node.nodeName());
                if (node.nodeName().equals("a"))
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertEquals(1, root.childNodeSize());
        assertEquals("b", root.childNode(0).nodeName());
        assertTrue(heads.contains("a"));
        assertTrue(heads.contains("b"));
    }


    @Test
    public void testTraverseDescendsIntoFirstChild() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList(
            "head:div:0",
            "head:p:1",
            "tail:p:1",
            "tail:div:0"), events);
    }


    @Test
    public void testFilterElementsBreaksOnStop() {
        Element a = new Element("a");
        Element b = new Element("b");
        Elements elements = new Elements(a, b);
        final List<String> visited = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                visited.add(node.nodeName());
                return FilterResult.STOP;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, elements);
        assertEquals(Arrays.asList("a"), visited);
        assertFalse(visited.contains("b"));
    }


    @Test
    public void testFilterSkipChildrenOnLeafAscendsToRoot() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        final List<String> tails = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                if (node.nodeName().equals("p"))
                    return FilterResult.SKIP_CHILDREN;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                tails.add(node.nodeName());
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertTrue("tail must be called for SKIP_CHILDREN node", tails.contains("p"));
        assertTrue("tail must be called for root", tails.contains("div"));
    }


    @Test
    public void testFilterDescendsIntoChildThenCompletes() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        final List<String> events = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertEquals(Arrays.asList(
            "head:div:0",
            "head:p:1",
            "tail:p:1",
            "tail:div:0"), events);
    }


    @Test
    public void testTraverseSingleNodeHeadThenTail() {
        Element root = new Element("div");
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList("head:div:0", "tail:div:0"), events);
    }


    @Test
    public void testFilterElementsBreakOnFirstStop() {
        Element a = new Element("a");
        Element b = new Element("b");
        Elements elements = new Elements(a, b);
        final List<String> visited = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                visited.add(node.nodeName());
                return FilterResult.STOP;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, elements);
        assertEquals(Arrays.asList("a"), visited);
        assertFalse(visited.contains("b"));
    }


    @Test
    public void testFilterElementsVisitsAllWhenNoStop() {
        Element a = new Element("a");
        Element b = new Element("b");
        Elements elements = new Elements(a, b);
        final List<String> visited = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                visited.add(node.nodeName());
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        NodeTraversor.filter(filter, elements);
        assertEquals(Arrays.asList("a", "b"), visited);
    }


    @Test
    public void testFilterRemoveRootWithSiblingNoChildren() {
        Element parent = new Element("div");
        final Element root = new Element("p");
        Element sibling = new Element("span");
        parent.appendChild(root);
        parent.appendChild(sibling);
        final List<String> heads = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                heads.add(node.nodeName());
                if (node == root)
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.REMOVE, result);
        assertEquals(Arrays.asList("p"), heads);
        // root itself is not removed because node==root returns before removal
        assertEquals(2, parent.childNodeSize());
    }


    @Test
    public void testFilterSingleNodeTailReturnsResult() {
        Element root = new Element("div");
        final List<String> events = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertEquals(Arrays.asList("head:div:0", "tail:div:0"), events);
    }


    @Test
    public void testTraverseLeafAscendsToRootAndBreaks() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList(
            "head:div:0",
            "head:p:1",
            "tail:p:1",
            "tail:div:0"), events);
    }


    @Test
    public void testFilterRemoveChildThenAscendToRoot() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        final List<String> events = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
                if (node.nodeName().equals("p"))
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertEquals(0, root.childNodeSize());
        assertEquals(Arrays.asList("head:div:0", "head:p:1", "tail:div:0"), events);
    }


    @Test
    public void testTraverseLeafAscendsAndBreaksAtRoot() {
        Element root = new Element("div");
        Element child = new Element("p");
        root.appendChild(child);
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList(
            "head:div:0",
            "head:p:1",
            "tail:p:1",
            "tail:div:0"), events);
    }


    @Test
    public void testTraverseSingleNodeNoChildrenNoSiblings() {
        Element root = new Element("div");
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList("head:div:0", "tail:div:0"), events);
    }


    @Test
    public void testFilterRemoveRootAndSiblingReturnsContinue() {
        Element parent = new Element("div");
        final Element root = new Element("p");
        Element sibling = new Element("span");
        parent.appendChild(root);
        parent.appendChild(sibling);
        final List<String> heads = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                heads.add(node.nodeName());
                return FilterResult.REMOVE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.REMOVE, result);
        assertEquals(Arrays.asList("p"), heads);
        // root itself is not removed because node==root returns before removal
        assertEquals(2, parent.childNodeSize());
    }


    @Test
    public void testFilterHeadStopOnRootReturnsImmediately() {
        Element root = new Element("div");
        root.appendChild(new Element("p"));
        final List<String> events = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
                return FilterResult.STOP;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.STOP, result);
        assertEquals(Arrays.asList("head:div:0"), events);
    }


    @Test
    public void testTraverseSingleRootNoChildrenNoSiblings() {
        Element root = new Element("div");
        final List<String> events = new ArrayList<>();
        NodeVisitor visitor = new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                events.add("head:" + node.nodeName() + ":" + depth);
            }
            @Override
            public void tail(Node node, int depth) {
                events.add("tail:" + node.nodeName() + ":" + depth);
            }
        };
        NodeTraversor.traverse(visitor, root);
        assertEquals(Arrays.asList("head:div:0", "tail:div:0"), events);
    }


    @Test
    public void testFilterSkipChildrenTailRemoveThenRemoveSiblingReturnsContinue() {
        Element root = new Element("div");
        Element a = new Element("a");
        Element b = new Element("b");
        root.appendChild(a);
        root.appendChild(b);
        final List<String> heads = new ArrayList<>();
        final List<String> tails = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                heads.add(node.nodeName());
                if (node.nodeName().equals("a"))
                    return FilterResult.SKIP_CHILDREN;
                if (node.nodeName().equals("b"))
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                tails.add(node.nodeName());
                if (node.nodeName().equals("a"))
                    return FilterResult.REMOVE;
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.CONTINUE, result);
        assertEquals(Arrays.asList("div", "a", "b"), heads);
        assertEquals(Arrays.asList("a", "div"), tails);
        // 'a' removed via tail REMOVE; 'b' removed via head REMOVE with no sibling
        assertEquals(0, root.childNodeSize());
    }


    @Test
    public void testFilterRemoveNodeWithSiblingThenStop() {
        Element parent = new Element("div");
        final Element root = new Element("p");
        Element sibling = new Element("span");
        parent.appendChild(root);
        parent.appendChild(sibling);
        final List<String> heads = new ArrayList<>();
        NodeFilter filter = new NodeFilter() {
            @Override
            public FilterResult head(Node node, int depth) {
                heads.add(node.nodeName());
                if (node == root)
                    return FilterResult.REMOVE;
                return FilterResult.STOP;
            }
            @Override
            public FilterResult tail(Node node, int depth) {
                return FilterResult.CONTINUE;
            }
        };
        FilterResult result = NodeTraversor.filter(filter, root);
        assertEquals(FilterResult.REMOVE, result);
        assertEquals(Arrays.asList("p"), heads);
        // root itself is not removed because node==root returns before removal
        assertEquals(2, parent.childNodeSize());
        assertEquals("p", parent.childNode(0).nodeName());
        assertEquals("span", parent.childNode(1).nodeName());
    }

    @Test
    public void  testPlaceHolder() {
        assertTrue(true); 
    }
}


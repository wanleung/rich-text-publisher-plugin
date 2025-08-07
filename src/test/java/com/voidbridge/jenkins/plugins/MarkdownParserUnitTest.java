package com.voidbridge.jenkins.plugins;

/*

The New BSD License

Copyright (c) 2025, Wan Leung Wong
All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

- Redistributions of source code must retain the above copyright notice, this
  list of conditions and the following disclaimer.

- Redistributions in binary form must reproduce the above copyright notice, this
  list of conditions and the following disclaimer in the documentation and/or
  other materials provided with the distribution.

- Neither the name of the Jenkins RuSalad Plugin nor the names of its
  contributors may be used to endorse or promote products derived from this
  software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

 */

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the MarkdownParser class
 */
public class MarkdownParserUnitTest {
    
    private MarkdownParser parser;
    
    @BeforeEach
    void setUp() {
        parser = new MarkdownParser();
    }
    
    @Test
    void testHeaders() {
        String markdown = "# H1\n## H2\n### H3";
        String expected = "<h1>H1</h1>\n<h2>H2</h2>\n<h3>H3</h3>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testBoldText() {
        String markdown = "This is **bold** text and __also bold__.";
        String expected = "<p>This is <strong>bold</strong> text and <strong>also bold</strong>.</p>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testItalicText() {
        String markdown = "This is *italic* text and _also italic_.";
        String expected = "<p>This is <em>italic</em> text and <em>also italic</em>.</p>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testInlineCode() {
        String markdown = "This is `inline code` in text.";
        String expected = "<p>This is <code>inline code</code> in text.</p>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testCodeBlock() {
        String markdown = "```\ncode block\n```";
        String expected = "<pre><code>code block</code></pre>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testLinks() {
        String markdown = "Check out [Google](https://google.com) for search.";
        String expected = "<p>Check out <a href=\"https://google.com\">Google</a> for search.</p>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testImages() {
        String markdown = "![Alt text](image.jpg)";
        String expected = "<p><img src=\"image.jpg\" alt=\"Alt text\" /></p>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testUnorderedList() {
        String markdown = "- Item 1\n- Item 2\n- Item 3";
        String expected = "<ul>\n<li>Item 1</li>\n<li>Item 2</li>\n<li>Item 3</li>\n</ul>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testOrderedList() {
        String markdown = "1. First\n2. Second\n3. Third";
        String expected = "<ol>\n<li>First</li>\n<li>Second</li>\n<li>Third</li>\n</ol>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testBlockquote() {
        String markdown = "> This is a quote";
        String expected = "<blockquote>This is a quote</blockquote>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testHorizontalRule() {
        String markdown = "Before\n---\nAfter";
        String expected = "<p>Before</p>\n<hr />\n<p>After</p>";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testEmptyInput() {
        String markdown = "";
        String expected = "";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testNullInput() {
        String markdown = null;
        String expected = "";
        String actual = parser.toHtml(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testStaticParseMethod() {
        String markdown = "# Hello\n\nThis is **bold**.";
        String expected = "<h1>Hello</h1>\n<p>This is <strong>bold</strong>.</p>";
        String actual = MarkdownParser.parse(markdown);
        assertEquals(expected, actual);
    }
    
    @Test
    void testComplexMarkdown() {
        String markdown = "# Main Title\n"
            + "\n"   
            + "This is a paragraph with **bold** and *italic*.\n"
            + "\n"
            + "## Code Example\n"
            + "\n"
            + "```java\n"
            + "System.out.println(\"Hello\");\n"
            + "```\n"
            + "\n"
            + "- List item 1\n"
            + "- List item 2\n"
            + "\n"
            + "> Important quote\n"
            + "\n"
            + "[Link](http://example.com)\n";
        
        String actual = parser.toHtml(markdown);
        
        // Check that various elements are present
        assertTrue(actual.contains("<h1>Main Title</h1>"));
        assertTrue(actual.contains("<strong>bold</strong>"));
        assertTrue(actual.contains("<em>italic</em>"));
        assertTrue(actual.contains("<pre><code>"));
        assertTrue(actual.contains("<ul>"));
        assertTrue(actual.contains("<li>List item 1</li>"));
        assertTrue(actual.contains("<blockquote>Important quote</blockquote>"));
        assertTrue(actual.contains("<a href=\"http://example.com\">Link</a>"));
    }
}

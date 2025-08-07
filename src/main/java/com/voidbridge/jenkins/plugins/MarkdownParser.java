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

import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.List;
import java.util.ArrayList;

/**
 * A simple Markdown to HTML parser that supports common Markdown syntax.
 * 
 * Supported features:
 * - Headers (# ## ### #### ##### ######)
 * - Bold (**text** or __text__)
 * - Italic (*text* or _text_)
 * - Code blocks (```code```)
 * - Inline code (`code`)
 * - Links ([text](url))
 * - Images (![alt](url))
 * - Unordered lists (- item or * item)
 * - Ordered lists (1. item)
 * - Blockquotes (> text)
 * - Horizontal rules (--- or ***)
 * - Line breaks and paragraphs
 */
public class MarkdownParser {
    
    // Regex patterns for different markdown elements
    private static final Pattern HEADER_PATTERN = Pattern.compile("^(#{1,6})\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern BOLD_PATTERN = Pattern.compile("(\\*\\*|__)(.*?)\\1");
    private static final Pattern ITALIC_PATTERN = Pattern.compile("(\\*|_)(.*?)\\1");
    private static final Pattern CODE_BLOCK_PATTERN = Pattern.compile("```(?:\\w+)?\\s*\\n([\\s\\S]*?)```");
    private static final Pattern INLINE_CODE_PATTERN = Pattern.compile("`([^`]+)`");
    private static final Pattern LINK_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\(([^\\)]+)\\)");
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]*)\\]\\(([^\\)]+)\\)");
    private static final Pattern UNORDERED_LIST_PATTERN = Pattern.compile("^[\\s]*[-*]\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern ORDERED_LIST_PATTERN = Pattern.compile("^[\\s]*\\d+\\.\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern BLOCKQUOTE_PATTERN = Pattern.compile("^>\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern HORIZONTAL_RULE_PATTERN = Pattern.compile("^(---|\\*\\*\\*)$", Pattern.MULTILINE);
    
    /**
     * Converts Markdown text to HTML.
     * 
     * @param markdown The markdown text to convert
     * @return The converted HTML text
     */
    public String toHtml(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) {
            return "";
        }
        
        String html = markdown;
        
        // Process block elements first
        html = processCodeBlocks(html);
        html = processHeaders(html);
        html = processHorizontalRules(html);
        html = processBlockquotes(html);
        html = processLists(html);
        
        // Process inline elements
        html = processImages(html);
        html = processLinks(html);
        html = processBold(html);
        html = processItalic(html);
        html = processInlineCode(html);
        
        // Process paragraphs last
        html = processParagraphs(html);
        
        return html.trim();
    }
    
    /**
     * Processes headers (# ## ### etc.)
     */
    private String processHeaders(String text) {
        Matcher matcher = HEADER_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            int level = matcher.group(1).length();
            String content = matcher.group(2);
            String replacement = String.format("<h%d>%s</h%d>", level, content, level);
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes bold text (**text** or __text__)
     */
    private String processBold(String text) {
        Matcher matcher = BOLD_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String content = matcher.group(2);
            matcher.appendReplacement(sb, "<strong>" + content + "</strong>");
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes italic text (*text* or _text_)
     */
    private String processItalic(String text) {
        Matcher matcher = ITALIC_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String content = matcher.group(2);
            matcher.appendReplacement(sb, "<em>" + content + "</em>");
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes code blocks (```code```)
     */
    private String processCodeBlocks(String text) {
        Matcher matcher = CODE_BLOCK_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String content = matcher.group(1).trim();
            String replacement = "<pre><code>" + escapeHtml(content) + "</code></pre>";
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes inline code (`code`)
     */
    private String processInlineCode(String text) {
        Matcher matcher = INLINE_CODE_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String content = matcher.group(1);
            matcher.appendReplacement(sb, "<code>" + escapeHtml(content) + "</code>");
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes links ([text](url))
     */
    private String processLinks(String text) {
        Matcher matcher = LINK_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String linkText = matcher.group(1);
            String url = matcher.group(2);
            String replacement = String.format("<a href=\"%s\">%s</a>", url, linkText);
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes images (![alt](url))
     */
    private String processImages(String text) {
        Matcher matcher = IMAGE_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String alt = matcher.group(1);
            String url = matcher.group(2);
            String replacement = String.format("<img src=\"%s\" alt=\"%s\" />", url, alt);
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes lists (both ordered and unordered)
     */
    private String processLists(String text) {
        text = processUnorderedLists(text);
        text = processOrderedLists(text);
        return text;
    }
    
    /**
     * Processes unordered lists (- item or * item)
     */
    private String processUnorderedLists(String text) {
        String[] lines = text.split("\n");
        List<String> result = new ArrayList<>();
        boolean inList = false;
        
        for (String line : lines) {
            Matcher matcher = UNORDERED_LIST_PATTERN.matcher(line);
            if (matcher.matches()) {
                if (!inList) {
                    result.add("<ul>");
                    inList = true;
                }
                result.add("<li>" + matcher.group(1) + "</li>");
            } else {
                if (inList) {
                    result.add("</ul>");
                    inList = false;
                }
                result.add(line);
            }
        }
        
        if (inList) {
            result.add("</ul>");
        }
        
        return String.join("\n", result);
    }
    
    /**
     * Processes ordered lists (1. item)
     */
    private String processOrderedLists(String text) {
        String[] lines = text.split("\n");
        List<String> result = new ArrayList<>();
        boolean inList = false;
        
        for (String line : lines) {
            Matcher matcher = ORDERED_LIST_PATTERN.matcher(line);
            if (matcher.matches()) {
                if (!inList) {
                    result.add("<ol>");
                    inList = true;
                }
                result.add("<li>" + matcher.group(1) + "</li>");
            } else {
                if (inList) {
                    result.add("</ol>");
                    inList = false;
                }
                result.add(line);
            }
        }
        
        if (inList) {
            result.add("</ol>");
        }
        
        return String.join("\n", result);
    }
    
    /**
     * Processes blockquotes (> text)
     */
    private String processBlockquotes(String text) {
        Matcher matcher = BLOCKQUOTE_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String content = matcher.group(1);
            matcher.appendReplacement(sb, "<blockquote>" + content + "</blockquote>");
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes horizontal rules (--- or ***)
     */
    private String processHorizontalRules(String text) {
        Matcher matcher = HORIZONTAL_RULE_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            matcher.appendReplacement(sb, "<hr />");
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Processes paragraphs (wraps text blocks in <p> tags)
     */
    private String processParagraphs(String text) {
        String[] lines = text.split("\n");
        List<String> result = new ArrayList<>();
        List<String> currentParagraph = new ArrayList<>();
        
        for (String line : lines) {
            line = line.trim();
            
            // Skip empty lines
            if (line.isEmpty()) {
                if (!currentParagraph.isEmpty()) {
                    String paragraphText = String.join(" ", currentParagraph).trim();
                    if (!paragraphText.isEmpty()) {
                        if (isHtmlElement(paragraphText)) {
                            result.add(paragraphText);
                        } else {
                            result.add("<p>" + paragraphText + "</p>");
                        }
                    }
                    currentParagraph.clear();
                }
                continue;
            }
            
            // If it's already an HTML element, add it directly
            if (isHtmlElement(line)) {
                if (!currentParagraph.isEmpty()) {
                    String paragraphText = String.join(" ", currentParagraph).trim();
                    if (!paragraphText.isEmpty()) {
                        result.add("<p>" + paragraphText + "</p>");
                    }
                    currentParagraph.clear();
                }
                result.add(line);
            } else {
                currentParagraph.add(line);
            }
        }
        
        // Handle remaining paragraph
        if (!currentParagraph.isEmpty()) {
            String paragraphText = String.join(" ", currentParagraph).trim();
            if (!paragraphText.isEmpty()) {
                if (isHtmlElement(paragraphText)) {
                    result.add(paragraphText);
                } else {
                    result.add("<p>" + paragraphText + "</p>");
                }
            }
        }
        
        return String.join("\n", result);
    }
    
    /**
     * Checks if a line is already an HTML element
     */
    private boolean isHtmlElement(String line) {
        // Check if line starts with an HTML tag
        return line.startsWith("<h") && line.contains(">") ||
               line.startsWith("<ul>") || line.startsWith("<ol>") ||
               line.startsWith("<li>") || line.startsWith("<blockquote>") || 
               line.startsWith("<hr") || line.startsWith("<pre>") || 
               line.startsWith("</");
    }
    
    /**
     * Escapes HTML characters
     */
    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    
    /**
     * Convenience method to parse markdown from a string
     * 
     * @param markdown The markdown string to parse
     * @return The HTML string
     */
    public static String parse(String markdown) {
        MarkdownParser parser = new MarkdownParser();
        return parser.toHtml(markdown);
    }
}

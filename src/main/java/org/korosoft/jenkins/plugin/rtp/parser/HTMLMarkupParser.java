package org.korosoft.jenkins.plugin.rtp.parser;

//import org.eclipse.mylyn.wikitext.confluence.core.ConfluenceLanguage;
//import org.eclipse.mylyn.wikitext.core.parser.builder.HtmlDocumentBuilder;
import net.sf.json.JSONObject;
import org.korosoft.jenkins.plugin.rtp.MarkupParser;
import org.korosoft.jenkins.plugin.rtp.Messages;

//import java.io.StringWriter;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

import java.util.Iterator;

/*

The New BSD License

Copyright (c) 2011-2013, Dmitry Korotkov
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

/**
 * HTML markup parser, using safelist in jsoup to escape the input HTML
 *
 * @author Dmitry Korotkov
 * @since 1.0
 */
public class HTMLMarkupParser implements MarkupParser {

    private Safelist htmlSafeList;
    private String[] tagAllowList;
    private String[] tagAttributesAllowList;

    public HTMLMarkupParser() {
        this.htmlSafeList = Safelist.relaxed();
        this.tagAllowList = null;
        this.tagAttributesAllowList = null;
    }

    public void setTagAllowListInString(String htmlTagAllowList) {
        if (htmlTagAllowList != null && !htmlTagAllowList.isEmpty()) {
            this.tagAllowList = htmlTagAllowList.trim().split("\\s*,\\s*");
            if (!this.tagAllowList[0].isEmpty()) {
                this.htmlSafeList.addTags(this.tagAllowList);
            }
        }
    }

    public void setTagAttributesListInString(String htmlTagAttributesAllowList) {
        if (htmlTagAttributesAllowList != null && !htmlTagAttributesAllowList.isEmpty()) {
            this.tagAttributesAllowList = htmlTagAttributesAllowList.trim().split("\\s*,\\s*");
            if (!this.tagAttributesAllowList[0].isEmpty()) {
                this.htmlSafeList.addAttributes(":all", this.tagAttributesAllowList);
            }
        }
    }

    public String parse(String markupText) {
        if (htmlSafeList == null) {
            htmlSafeList = Safelist.relaxed();
        }
        return Jsoup.clean(markupText, htmlSafeList);
    }

    public String getName() {
        return Messages.html();
    }
}

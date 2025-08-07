package org.korosoft.jenkins.plugin.rtp.parser;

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

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Test for HTML markup parser
 *
 * @author wanleung
 * @since 1.0
 */
public class HTMLMarkupParserTest {
    private HTMLMarkupParser parser;

    @Before
    public void setUp() {
        parser = new HTMLMarkupParser();
    }

    @Test
    public void testOnclick() throws Exception {
        String text = parser.parse("<p><a href='https://example.com/' onclick='stealCookies()'>Link</a></p>");
        Assert.assertTrue("HTML Text should not contain onclick", !text.contains("onclick="));
    }

    @Test
    public void testScript() throws Exception {
        String text = parser.parse("<p><script>alert()</script></p>");
        Assert.assertTrue("HTML Text should not contain script", !text.contains("script"));
    }

    @Test
    public void testAddScript() throws Exception {
        parser.setTagAllowListInString("script");
        String text = parser.parse("<p><script>alert()</script></p>");
        Assert.assertTrue("HTML Text should contain script", text.contains("script"));
    }

    @Test
    public void testAddahref() throws Exception {
        parser.setTagAttributesListInString("class");
        String text = parser.parse("<p><div class=\"view\">aaa</div></p>");
        Assert.assertTrue("HTML Text should contain class", text.contains("class"));
        String text2 = parser.parse("<p class=\"view\">bbb</p>");
        Assert.assertTrue("HTML Text should contain class", text2.contains("class"));
    }

}

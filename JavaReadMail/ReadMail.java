package com.chenyijun.maildemo.JavaReadMail;

// Jakarta Mail 核心包，提供 Session、Store、Folder、Message 等邮件操作能力
import jakarta.mail.*;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.FlagTerm;

import java.util.Arrays;
import java.util.Properties;

/**
 * 读取邮箱中未读邮件的示例程序（基于 IMAP 协议）
 * 适用于 Gmail / QQ / 163 / Outlook 等支持 IMAP 的邮箱
 */
public class ReadMail {

    public static void main(String[] args) throws Exception {

        // IMAP 服务器地址（Gmail）
        String host = "imap.gmail.com";
        // 邮箱账号
        String username = "cyj050408@gmail.com";
        // 邮箱“应用专用密码”（不是邮箱登录密码）
        String password = "akxo zqby pzlm nahi";


        Properties props = new Properties();

        props.put("mail.store.protocol", "imap"); // 使用 IMAP 协议
        props.put("mail.imap.host", host); // IMAP 服务器地址
        props.put("mail.imap.port", "993"); // IMAP SSL 端口（993 是标准端口）
        props.put("mail.imap.ssl.enable", "true"); // 启用 SSL 加密


        // 设置 SOCKS5 代理地址（本机）
        props.put("mail.imap.socks.host", "127.0.0.1");
        // SOCKS5 代理端口（如 Clash / V2Ray）
        props.put("mail.imap.socks.port", "64384");


        // 创建邮件 Session（会话）
        Session session = Session.getInstance(props);
        // 获取 IMAP Store（邮箱存储对象）
        Store store = session.getStore("imap");
        // 使用账号 + 应用密码登录邮箱服务器
        store.connect(username, password);


        // 获取 INBOX（收件箱）文件夹
        Folder inbox = store.getFolder("INBOX");
        // 以只读方式打开（READ_ONLY 不会改变邮件状态）
        inbox.open(Folder.READ_ONLY);


        // 定义“已读”标记
        Flags seen = new Flags(Flags.Flag.SEEN);
        // false 表示：搜索“未读”邮件
        FlagTerm unseenFlagTerm = new FlagTerm(seen, false);

        // 根据条件搜索邮件
        Message[] messages = inbox.search(unseenFlagTerm);
        System.out.println("未读邮件数量: " + messages.length);


        // 遍历并读取邮件内容
        for (int i = 0; i < messages.length; i++) {

            // 将 Message 强转为 MimeMessage（支持更丰富的邮件信息）
            MimeMessage msg = (MimeMessage) messages[i];

            System.out.println("==============");
            System.out.println("标题: " + msg.getSubject());                 // 邮件标题
            System.out.println("发件人: " + msg.getFrom()[0]);             // 发件人
            System.out.println("发送日期: " + msg.getSentDate());          // 发送时间
            System.out.println("收件人: " + Arrays.toString(msg.getAllRecipients()));
            System.out.println("回复地址：" + Arrays.toString(msg.getReplyTo()));
            System.out.println("收件时间：" + msg.getReceivedDate());
            System.out.println("邮件标记：" + msg.getFlags());
            System.out.println("-------------------");
            System.out.println("邮件内容：");

            // 读取并解析邮件正文（兼容 text/plain、text/html、multipart）
            System.out.println(getTextFromMessage(msg));
        }


        // 关闭文件夹
        inbox.close();
        // 断开与邮箱服务器的连接
        store.close();
    }

    /**
     * 根据邮件类型提取正文内容
     * 兼容：
     * - text/plain
     * - text/html
     * - multipart（含附件、内嵌内容）
     */
    public static String getTextFromMessage(Message message) throws Exception {

        // 纯文本邮件
        if (message.isMimeType("text/plain")) {
            return message.getContent().toString();
        }

        // HTML 邮件
        if (message.isMimeType("text/html")) {
            return message.getContent().toString();
        }

        // 多部分邮件（正文 + 附件 + 内嵌资源）
        if (message.isMimeType("multipart/*")) {
            MimeMultipart mimeMultipart =
                    (MimeMultipart) message.getContent();
            return getTextFromMimeMultipart(mimeMultipart);
        }

        return "";
    }

    /**
     * 递归解析 multipart 邮件内容
     */
    private static String getTextFromMimeMultipart(MimeMultipart mimeMultipart)
            throws Exception {

        StringBuilder result = new StringBuilder();

        // 遍历 multipart 中的每一部分
        for (int i = 0; i < mimeMultipart.getCount(); i++) {

            BodyPart bodyPart = mimeMultipart.getBodyPart(i);

            // 纯文本内容
            if (bodyPart.isMimeType("text/plain")) {
                result.append(bodyPart.getContent());
            }
            // HTML 内容
            else if (bodyPart.isMimeType("text/html")) {
                result.append(bodyPart.getContent());
            }
            // 如果仍然是 multipart（嵌套），递归解析
            else if (bodyPart.getContent() instanceof MimeMultipart) {
                result.append(
                        getTextFromMimeMultipart(
                                (MimeMultipart) bodyPart.getContent()
                        )
                );
            }
        }

        return result.toString();
    }
}

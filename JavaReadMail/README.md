# ReadMail – Gmail 未读邮件抓取工具

一个基于 Jakarta Mail（原 JavaMail）的 CLI 示例，通过 IMAP over SOCKS5 拉取 Gmail 未读邮件并打印关键信息。

---

## 功能
- 连接 Gmail IMAP（可迁移至 QQ/163/Outlook 等）
- 通过本地 SOCKS5 代理（Clash/V2Ray 等）联网
- 仅读取**未读邮件**，避免重复处理
- 自动识别 `text/plain`、`text/html` 及 `multipart/*` 格式，提取正文
- 输出字段：标题、发件人、收件人、发送/接收时间、Flags、正文
- 后续可以通过更改配置更改相应信息，如读取邮件状态，可读取字段等

---

## 使用前准备
1. **开启 Gmail IMAP**  
   Gmail 设置 → 转发和 POP/IMAP → 启用 IMAP

2. **生成专用 App Password**  
   Google 账号 → 安全性 → 两步验证 → 应用专用密码  
   把生成的 16 位密码填到 `password` 变量（**不要**再用登录密码）

3. **本地 SOCKS5 代理**  
   默认指向 `127.0.0.1:54297`（Clash 默认端口）。如用其他端口，改 `mail.imap.socks.port` 即可。  
   若无需代理，把两行 `socks.*` 配置删除即可。

---

## 快速开始
```bash
# 克隆或拷贝 ReadMail.java
# 确保 JDK 11+
mvn dependency:copy -Dartifact=jakarta.mail:jakarta.mail-api:2.1.2 -DoutputDirectory=lib
mvn dependency:copy -Dartifact=org.eclipse.angus:angus-mail:2.0.3 -DoutputDirectory=lib

# 编译
javac -cp "lib/*" ReadMail.java

# 运行
java -cp ".:lib/*" ReadMail
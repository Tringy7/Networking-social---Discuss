# Discuss Automated Test Execution

Generated: 2026-11-30T17:10:04.324022+07:00

736 PASSED; 2 FAILED.

See [findings](../findings.md), [module results](modules.md), [coverage](coverage.md), and [scope matrix](../scope-matrix.md).

Results reflect current execution artifacts. NOT RUN means no current evidence; BLOCKED means an infrastructure prerequisite prevented execution. Detailed assertions remain in the linked test source. No requirements coverage percentage is implied.

| Level | PASSED | FAILED | SKIPPED | BLOCKED | NOT RUN |
| --- | ---: | ---: | ---: | ---: | ---: |
| Backend E2E | 13 | 1 | 0 | 0 | 0 |
| Backend Integration | 236 | 0 | 0 | 0 | 0 |
| Backend Unit | 452 | 0 | 0 | 0 | 0 |
| Browser E2E | 3 | 1 | 0 | 0 | 0 |
| Frontend Integration | 18 | 0 | 0 | 0 | 0 |
| Frontend Unit | 14 | 0 | 0 | 0 | 0 |

Full case fields and coverage counters are in [execution.json](execution.json); [execution.csv](execution.csv) opens in spreadsheet applications.

## Cases

| ID | Level | Module | Scenario | Status | Seconds |
| --- | --- | --- | --- | --- | ---: |
| DISCUSS-C49861E203 | Backend Unit | entity | identifies Moderation Removal Including Older Records(Post Status, Post Status, Long, boolean)[1] | PASSED | 0.305 |
| DISCUSS-601CDE5BC5 | Backend Unit | entity | identifies Moderation Removal Including Older Records(Post Status, Post Status, Long, boolean)[2] | PASSED | 0.004 |
| DISCUSS-AC80FBC3E3 | Backend Unit | entity | identifies Moderation Removal Including Older Records(Post Status, Post Status, Long, boolean)[3] | PASSED | 0.003 |
| DISCUSS-CA7BE71503 | Backend Unit | entity | identifies Moderation Removal Including Older Records(Post Status, Post Status, Long, boolean)[4] | PASSED | 0.003 |
| DISCUSS-FA2C51C5FA | Backend Unit | entity | identifies Moderation Removal Including Older Records(Post Status, Post Status, Long, boolean)[5] | PASSED | 0.004 |
| DISCUSS-16120C2E31 | Backend Unit | community | to Member DTOPreserves Identity And Uses Username Without Profile | PASSED | 0.084 |
| DISCUSS-A72D47D738 | Backend Unit | community | to Member DTOFalls Back To Username For Blank Profile Name(String)[1] | PASSED | 0.099 |
| DISCUSS-B0275B18FF | Backend Unit | community | to Member DTOFalls Back To Username For Blank Profile Name(String)[2] | PASSED | 0.005 |
| DISCUSS-416D33D14E | Backend Unit | community | to Member DTOFalls Back To Username For Blank Profile Name(String)[3] | PASSED | 0.004 |
| DISCUSS-1C006C7BCD | Backend Unit | community | to Member DTOFalls Back To Username For Blank Profile Name(String)[4] | PASSED | 0.005 |
| DISCUSS-E78AF7A87D | Backend Unit | community | to Member DTOUses Profile Display Name And Public Avatar Url | PASSED | 0.046 |
| DISCUSS-7C5DD9426D | Backend Unit | admin | unlock Community Audits Successful Status Change | PASSED | 0.045 |
| DISCUSS-A575EDD887 | Backend Unit | admin | search Communities Passes Search And Filters To Management Query | PASSED | 0.013 |
| DISCUSS-9CE035F959 | Backend Unit | admin | lock Community Audits Successful Status Change | PASSED | 0.007 |
| DISCUSS-B1E6A29354 | Backend Unit | admin | lock Community Does Not Duplicate Audit When Already Locked | PASSED | 0.005 |
| DISCUSS-AA70ECEA84 | Backend Unit | admin | get Communities Preserves Management Filters | PASSED | 0.004 |
| DISCUSS-F03E34A0BC | Backend Unit | admin | get Community Detail Uses Internal Lookup For Inactive Communities | PASSED | 0.01 |
| DISCUSS-B805A51FE9 | Backend Unit | admin | unlock Community Does Not Duplicate Audit When Already Active | PASSED | 0.004 |
| DISCUSS-DAE9947FEE | Backend Unit | admin | get Posts Passes Status Community And Search To Management Query | PASSED | 0.008 |
| DISCUSS-D466DE2BE1 | Backend Unit | admin | delete Audits After Successful Deletion | PASSED | 0.02 |
| DISCUSS-C3B372142B | Backend Unit | admin | get Detail Uses Management Lookup | PASSED | 0.169 |
| DISCUSS-C1380D1DD7 | Backend Unit | admin | restore Returns Restored Response And Audits Its Status | PASSED | 0.009 |
| DISCUSS-38189352A2 | Backend Unit | admin | delete Does Not Audit When Deletion Fails | PASSED | 0.033 |
| DISCUSS-A95C81B375 | Backend Unit | admin | review Applies Target Specific Action And Audits Decision(Report Target Type, Report Moderation Action)[1] | PASSED | 0.12 |
| DISCUSS-70D811D255 | Backend Unit | admin | review Applies Target Specific Action And Audits Decision(Report Target Type, Report Moderation Action)[2] | PASSED | 0.008 |
| DISCUSS-1240B6B922 | Backend Unit | admin | review Applies Target Specific Action And Audits Decision(Report Target Type, Report Moderation Action)[3] | PASSED | 0.012 |
| DISCUSS-66C38A8BD5 | Backend Unit | admin | list Routes Target Type To Its Query Service(Report Target Type)[1] | PASSED | 0.005 |
| DISCUSS-3BD0D2A8CD | Backend Unit | admin | list Routes Target Type To Its Query Service(Report Target Type)[2] | PASSED | 0.004 |
| DISCUSS-666A127204 | Backend Unit | admin | list Routes Target Type To Its Query Service(Report Target Type)[3] | PASSED | 0.005 |
| DISCUSS-B7A8E24C74 | Backend Unit | admin | list Routes Target Type To Its Query Service(Report Target Type)[4] | PASSED | 0.003 |
| DISCUSS-967FD2D08E | Backend Unit | admin | review Defaults To Reviewed Without Removing Content | PASSED | 0.013 |
| DISCUSS-B132C0A870 | Backend Unit | admin | get Target Returns Moderation Evidence | PASSED | 0.005 |
| DISCUSS-109C6204E8 | Backend Unit | admin | get Detail Returns Reviewed Target Details | PASSED | 0.003 |
| DISCUSS-62FDEA4480 | Backend Unit | admin | rejects Invalid Moderation Actions Before Changing Anything(Report Target Type, Report Status, Report Moderation Action)[1] | PASSED | 0.029 |
| DISCUSS-099BB7393F | Backend Unit | admin | rejects Invalid Moderation Actions Before Changing Anything(Report Target Type, Report Status, Report Moderation Action)[2] | PASSED | 0.003 |
| DISCUSS-9C5DA3857B | Backend Unit | admin | rejects Invalid Moderation Actions Before Changing Anything(Report Target Type, Report Status, Report Moderation Action)[3] | PASSED | 0.002 |
| DISCUSS-10A7BC49DF | Backend Unit | admin | update Thresholds Persists Ranks And Records Audit | PASSED | 0.451 |
| DISCUSS-6A80AA5A28 | Backend Unit | admin | stats Keeps User Community Post And Comment Counts In Their Correct Fields | PASSED | 0.072 |
| DISCUSS-BD081B9C1D | Backend Unit | admin | admin Cannot Lock Own Account | PASSED | 0.006 |
| DISCUSS-92A8344813 | Backend Unit | admin | get Users Maps Suspended Filter And Account Status To Admin Contract | PASSED | 0.035 |
| DISCUSS-669FE117B0 | Backend Unit | admin | unlocking Records Audit Only For AStatus Change | PASSED | 0.008 |
| DISCUSS-6FD26A3807 | Backend Unit | admin | search Users Passes Search Status Role And Pagination | PASSED | 0.004 |
| DISCUSS-FD2255A6ED | Backend Unit | audit | list Maps Stored Audit Details And Pagination | PASSED | 0.029 |
| DISCUSS-68ADA32DDA | Backend Unit | audit | record Captures Current Actor Action Target And Note | PASSED | 0.005 |
| DISCUSS-C3571EFAF7 | Backend Unit | audit | record Community Report Decision Uses Staff Actor And Decision Specific Action(Report Status)[1] | PASSED | 0.005 |
| DISCUSS-2F3BE90E21 | Backend Unit | audit | record Community Report Decision Uses Staff Actor And Decision Specific Action(Report Status)[2] | PASSED | 0.004 |
| DISCUSS-DB7889B362 | Backend Unit | auth | request Change Password Otp Uses Current Local Account | PASSED | 1.274 |
| DISCUSS-0A2447E3BC | Backend Unit | auth | requires Change Password Token Bound To Current User And Purpose | PASSED | 0.024 |
| DISCUSS-19932881E2 | Backend Unit | auth | register Rejects Taken Username For New Account | PASSED | 0.016 |
| DISCUSS-8D1507138F | Backend Unit | auth | does Not Consume Reset Token When Password Is Unchanged | PASSED | 0.017 |
| DISCUSS-8A3BEF4255 | Backend Unit | auth | issues Tokens For Active Account | PASSED | 0.053 |
| DISCUSS-08E1985D62 | Backend Unit | auth | reset Password Stores Encoded Password Revokes Sessions And Consumes Token | PASSED | 0.011 |
| DISCUSS-AC1785E200 | Backend Unit | auth | resend Otp Normalizes Email Before Delegating | PASSED | 0.008 |
| DISCUSS-D901C32E9B | Backend Unit | auth | verify Email And Issue Tokens Activates Account And Creates Profile And Privacy | PASSED | 0.015 |
| DISCUSS-62823382CF | Backend Unit | auth | rejects Password Reset For Google Account | PASSED | 0.016 |
| DISCUSS-CBF6E4109D | Backend Unit | auth | verify Change Password Otp Binds Token To Purpose And Current Account | PASSED | 0.013 |
| DISCUSS-0F39DC10DA | Backend Unit | auth | register Rejects Active Email Without Sending Otp | PASSED | 0.012 |
| DISCUSS-C1DDCC76B3 | Backend Unit | auth | verify Forgot Password Issues Token Only After Otp Verification | PASSED | 0.008 |
| DISCUSS-CD2F4B74E1 | Backend Unit | auth | verify Change Password Otp Rejects Incorrect Code Without Issuing Token | PASSED | 0.023 |
| DISCUSS-A29D0DC346 | Backend Unit | auth | forgot Password Sends Recovery Otp For Active Local Account | PASSED | 0.014 |
| DISCUSS-F89DD51956 | Backend Unit | auth | register Creates Pending Local Account With Encoded Password And Normalized Email | PASSED | 0.098 |
| DISCUSS-3223DBE3C5 | Backend Unit | auth | change Password Consumes Bound Token And Revokes Existing Sessions | PASSED | 0.009 |
| DISCUSS-84D553A4AD | Backend Unit | auth | register Refreshes Pending Account And Uses Username For Blank Display Name | PASSED | 0.01 |
| DISCUSS-1249ED53A2 | Backend Unit | auth | verify Email And Issue Tokens Stops When Otp Verification Fails | PASSED | 0.01 |
| DISCUSS-4DE73B9984 | Backend Unit | auth | maps Bad Credentials And Does Not Issue Tokens | PASSED | 0.007 |
| DISCUSS-1DEECB773D | Backend Unit | auth | rejects Inactive Accounts(User Status, Auth Error Code)[1] | PASSED | 0.013 |
| DISCUSS-6BEF37B479 | Backend Unit | auth | rejects Inactive Accounts(User Status, Auth Error Code)[2] | PASSED | 0.009 |
| DISCUSS-55AC699432 | Backend Unit | auth | rejects Inactive Accounts(User Status, Auth Error Code)[3] | PASSED | 0.019 |
| DISCUSS-5E1BB765F0 | Backend Unit | auth | is In Cooldown Requires Existing Purpose Specific Cooldown Key(Boolean, boolean)[1] | PASSED | 6.687 |
| DISCUSS-566E135DA9 | Backend Unit | auth | is In Cooldown Requires Existing Purpose Specific Cooldown Key(Boolean, boolean)[2] | PASSED | 0.033 |
| DISCUSS-23057EC8DA | Backend Unit | auth | is In Cooldown Requires Existing Purpose Specific Cooldown Key(Boolean, boolean)[3] | PASSED | 0.016 |
| DISCUSS-CFE901F5ED | Backend Unit | auth | should Generate Six Digits With Expiry And Reset Attempts | PASSED | 0.054 |
| DISCUSS-663284B685 | Backend Unit | auth | should Reject Invalid Code Without Consuming Stored Otp(String)[1] | PASSED | 0.031 |
| DISCUSS-48F05F9ADC | Backend Unit | auth | should Reject Invalid Code Without Consuming Stored Otp(String)[2] | PASSED | 0.023 |
| DISCUSS-D9762AC5D3 | Backend Unit | auth | should Reject Invalid Code Without Consuming Stored Otp(String)[3] | PASSED | 0.029 |
| DISCUSS-D020AFC8BD | Backend Unit | auth | should Reject Invalid Code Without Consuming Stored Otp(String)[4] | PASSED | 0.021 |
| DISCUSS-A2B49BC093 | Backend Unit | auth | should Reject Invalid Code Without Consuming Stored Otp(String)[5] | PASSED | 0.034 |
| DISCUSS-2E202DFAEE | Backend Unit | auth | should Reject Sixth Attempt Even When Code Matches | PASSED | 0.027 |
| DISCUSS-F34E584B67 | Backend Unit | auth | should Consume Matching Code At Fifth Attempt | PASSED | 0.032 |
| DISCUSS-5BEF2972C3 | Backend Unit | auth | get Cooldown Seconds Returns Configured Resend Delay | PASSED | 0.012 |
| DISCUSS-C24AF2D5AC | Backend Unit | auth | get Email By Token Rejects Missing Or Expired Token | PASSED | 0.02 |
| DISCUSS-5AE3E450DC | Backend Unit | auth | get Email By Token Resolves The Stored Hash Without Consuming It | PASSED | 0.034 |
| DISCUSS-454B4F489C | Backend Unit | auth | generate Token Returns Url Safe Secret And Stores Only Its Hash With Expiry | PASSED | 0.043 |
| DISCUSS-9F10A06323 | Backend Unit | auth | get Email By Token Rejects Blank Token Before Redis Access(String)[1] | PASSED | 0.016 |
| DISCUSS-E05778A885 | Backend Unit | auth | get Email By Token Rejects Blank Token Before Redis Access(String)[2] | PASSED | 0.01 |
| DISCUSS-1F3CFB0CDE | Backend Unit | auth | get Email By Token Rejects Blank Token Before Redis Access(String)[3] | PASSED | 0.028 |
| DISCUSS-CBE19F2996 | Backend Unit | auth | get Email By Token Rejects Blank Token Before Redis Access(String)[4] | PASSED | 0.01 |
| DISCUSS-2C4EF02E19 | Backend Unit | auth | consume Token Rejects Blank Token Before Redis Access(String)[1] | PASSED | 0.018 |
| DISCUSS-247604F439 | Backend Unit | auth | consume Token Rejects Blank Token Before Redis Access(String)[2] | PASSED | 0.024 |
| DISCUSS-8F31E89663 | Backend Unit | auth | consume Token Rejects Blank Token Before Redis Access(String)[3] | PASSED | 0.017 |
| DISCUSS-BC98880A34 | Backend Unit | auth | consume Token Rejects Blank Token Before Redis Access(String)[4] | PASSED | 0.014 |
| DISCUSS-8A3B406A5C | Backend Unit | auth | consume Token Deletes The Hashed Key | PASSED | 0.015 |
| DISCUSS-AC1F36B27A | Backend Unit | auth | consume Token Rejects Replay After Successful Deletion | PASSED | 0.027 |
| DISCUSS-67C521B26B | Backend Unit | auth | validate Rejects Revoked Session | PASSED | 0.028 |
| DISCUSS-040F0663E2 | Backend Unit | auth | validate Rejects Expired Session | PASSED | 0.002 |
| DISCUSS-2F86173131 | Backend Unit | auth | validate Rejects Unknown Session | PASSED | 0.009 |
| DISCUSS-CFF35F311B | Backend Unit | auth | validate Rejects Non String Session Claim Without Database Lookup | PASSED | 0.006 |
| DISCUSS-6CAFEBDD39 | Backend Unit | auth | validate Rejects Session Owned By Another Token Subject | PASSED | 0.124 |
| DISCUSS-FD500282F8 | Backend Unit | auth | validate Rejects Missing Session Claim Without Database Lookup | PASSED | 0.007 |
| DISCUSS-1436825B8C | Backend Unit | auth | validate Accepts Active Unexpired Session For Token Subject | PASSED | 0.005 |
| DISCUSS-4585D87467 | Backend Unit | auth | validate Rejects Inactive Session Owner(User Status)[1] | PASSED | 0.005 |
| DISCUSS-52B10B615E | Backend Unit | auth | validate Rejects Inactive Session Owner(User Status)[2] | PASSED | 0.008 |
| DISCUSS-983D330F6D | Backend Unit | auth | validate Rejects Inactive Session Owner(User Status)[3] | PASSED | 0.003 |
| DISCUSS-E17907360A | Backend Unit | auth | handle User Has Status Pending Activates Google Account And Removes Local Password | PASSED | 0.017 |
| DISCUSS-C5399E83D2 | Backend Unit | auth | login With Provider Creates Active Google Account With Normalized Email | PASSED | 0.037 |
| DISCUSS-D83D82C373 | Backend Unit | auth | login With Provider Rejects Unverified Provider Email | PASSED | 0.006 |
| DISCUSS-470FA5F227 | Backend Unit | auth | login With Provider Reuses Existing Active Account | PASSED | 0.014 |
| DISCUSS-EF238446A6 | Backend Unit | auth | rejects Missing Refresh Token Before Looking Up Session(String)[1] | PASSED | 0.241 |
| DISCUSS-603A1A093C | Backend Unit | auth | rejects Missing Refresh Token Before Looking Up Session(String)[2] | PASSED | 0.003 |
| DISCUSS-C1C767A230 | Backend Unit | auth | rejects Missing Refresh Token Before Looking Up Session(String)[3] | PASSED | 0.006 |
| DISCUSS-FE8A4F1C3E | Backend Unit | auth | issue Tokens Creates Device Session And Stores Hashed Refresh Token | PASSED | 0.022 |
| DISCUSS-F384EC458B | Backend Unit | auth | list Sessions Marks Current Device And Restricts To Current User | PASSED | 0.013 |
| DISCUSS-DF3C698ECF | Backend Unit | auth | revoke Session Revokes Owned Device And Reports Whether It Is Current | PASSED | 0.01 |
| DISCUSS-A57C579D31 | Backend Unit | auth | refresh Token Reuse Revokes The Entire Compromised Session | PASSED | 0.014 |
| DISCUSS-A1E3402FB2 | Backend Unit | auth | refresh Token Rotates Old Token Within Its Existing Session | PASSED | 0.014 |
| DISCUSS-90EEA3EFD5 | Backend Unit | auth | revoke Refresh Token Revokes Cookie Session And All Its Tokens | PASSED | 0.008 |
| DISCUSS-0F0AF843F8 | Backend Unit | auth | revoke All User Tokens Revokes All Active Device And Refresh Tokens | PASSED | 0.007 |
| DISCUSS-CCFE4C48B0 | Backend Unit | auth | revoke Session Cannot Revoke Another Users Device | PASSED | 0.01 |
| DISCUSS-9B31868A0A | Backend Unit | auth | rejects Revoked Session Before Looking Up Refresh Token | PASSED | 0.012 |
| DISCUSS-E0A50EB456 | Backend Unit | auth | rejects Expired Stored Token Without Rotating It | PASSED | 0.008 |
| DISCUSS-A4E4F7CCF6 | Backend Unit | chat | mark Conversation As Read Advances Read Cursor And Publishes Receipt | PASSED | 0.012 |
| DISCUSS-DD9A612610 | Backend Unit | chat | get Conversation Checks Membership And Returns Peer Information | PASSED | 0.016 |
| DISCUSS-321ACAE8D3 | Backend Unit | chat | build Conversation Response Hides Recalled Preview Text | PASSED | 0.008 |
| DISCUSS-06F0037916 | Backend Unit | chat | mark Conversation As Read Does Not Move Cursor Backwards Or Publish Duplicate Receipt | PASSED | 0.004 |
| DISCUSS-D247C8C291 | Backend Unit | chat | update Conversation Preferences Updates Only Provided Fields For Current Member | PASSED | 0.007 |
| DISCUSS-AC73D0E13C | Backend Unit | chat | list Conversations Returns Only Current Users Memberships | PASSED | 0.006 |
| DISCUSS-EF572D85B7 | Backend Unit | chat | send Message Rejects More Than Four Attachments Before Storing | PASSED | 0.008 |
| DISCUSS-2F92AE3F28 | Backend Unit | chat | send Message Requires Reply Target To Be Visible Before Inserting | PASSED | 0.01 |
| DISCUSS-8F145C700B | Backend Unit | chat | edit Message Rejects Another Senders Message | PASSED | 0.006 |
| DISCUSS-B8028D7598 | Backend Unit | chat | edit Message Changes Owned Visible Text And Publishes Event | PASSED | 0.007 |
| DISCUSS-2A63741ACF | Backend Unit | chat | get Message History Checks Membership And Avoids Attachment Queries For Empty History | PASSED | 0.004 |
| DISCUSS-01C7896871 | Backend Unit | chat | edit Message Rejects Recalled Message | PASSED | 0.004 |
| DISCUSS-A20F5F8C32 | Backend Unit | chat | send Message Rejects Empty Text Without Files | PASSED | 0.004 |
| DISCUSS-9619677BD3 | Backend Unit | chat | send Message Persists New Message And Publishes Change | PASSED | 0.011 |
| DISCUSS-0F9FD495D5 | Backend Unit | chat | hide Message For Current User Is Idempotent And Does Not Hide For Peer | PASSED | 0.011 |
| DISCUSS-48B8355FE6 | Backend Unit | chat | recall Message Records Recall Only Once | PASSED | 0.004 |
| DISCUSS-A898FFC0F4 | Backend Unit | chat | send Message Reuses Client Id Without Inserting Or Publishing Again | PASSED | 0.006 |
| DISCUSS-91AFAD3A7A | Backend Unit | chat | set User Blocked Does Not Duplicate Existing Block | PASSED | 0.015 |
| DISCUSS-B76C1787D8 | Backend Unit | chat | update Incoming Chat Preference Creates Current Users Settings(boolean)[1] | PASSED | 0.009 |
| DISCUSS-5725F650F9 | Backend Unit | chat | update Incoming Chat Preference Creates Current Users Settings(boolean)[2] | PASSED | 0.006 |
| DISCUSS-8033E154CA | Backend Unit | chat | allows New Conversations Defaults To True Without Settings | PASSED | 0.003 |
| DISCUSS-5B33D37147 | Backend Unit | chat | set User Blocked Creates Block For Current User And Peer | PASSED | 0.009 |
| DISCUSS-53136F9CCD | Backend Unit | chat | set User Blocked Rejects Self Without Database Mutation | PASSED | 0.003 |
| DISCUSS-294C0F22B0 | Backend Unit | chat | set User Blocked False Deletes Only Current Users Block | PASSED | 0.004 |
| DISCUSS-A6710597EB | Backend Unit | chat | allows New Conversations Returns Explicit Preference(boolean)[1] | PASSED | 0.006 |
| DISCUSS-DE9902CA93 | Backend Unit | chat | allows New Conversations Returns Explicit Preference(boolean)[2] | PASSED | 0.002 |
| DISCUSS-6A61CA544A | Backend Unit | chat | update Message Reaction Rejects Unsupported Code Without Saving | PASSED | 0.007 |
| DISCUSS-8B085D982A | Backend Unit | chat | update Message Reaction Null Deletes Only The Actors Reaction | PASSED | 0.009 |
| DISCUSS-A57ABB426E | Backend Unit | chat | update Message Reaction Stores Supported Reaction For Current User(String)[1] | PASSED | 0.044 |
| DISCUSS-A57CA14639 | Backend Unit | chat | update Message Reaction Stores Supported Reaction For Current User(String)[2] | PASSED | 0.029 |
| DISCUSS-2A8F17B9BB | Backend Unit | chat | update Message Reaction Stores Supported Reaction For Current User(String)[3] | PASSED | 0.006 |
| DISCUSS-DB547D4E74 | Backend Unit | chat | update Message Reaction Stores Supported Reaction For Current User(String)[4] | PASSED | 0.002 |
| DISCUSS-064FB14113 | Backend Unit | chat | update Message Reaction Stores Supported Reaction For Current User(String)[5] | PASSED | 0.005 |
| DISCUSS-DE8E966B95 | Backend Unit | chat | update Message Reaction Stores Supported Reaction For Current User(String)[6] | PASSED | 0.007 |
| DISCUSS-09679A2F5A | Backend Unit | chat | open Conversation And Send Message Reuses Existing Direct Conversation | PASSED | 0.012 |
| DISCUSS-E012FFD3E5 | Backend Unit | chat | open Conversation And Send Message Creates Accepted Conversation With Both Participants | PASSED | 0.017 |
| DISCUSS-81920016E9 | Backend Unit | chat | open Conversation And Send Message Honors Peer Privacy Before Creating Conversation | PASSED | 0.006 |
| DISCUSS-BF2397F56F | Backend Unit | chat | decide Pending Chat Request Lets Recipient Accept And Publishes Change | PASSED | 0.011 |
| DISCUSS-A5471DB434 | Backend Unit | chat | open Conversation And Send Message Rejects Self Messaging | PASSED | 0.004 |
| DISCUSS-62C5E9D0CD | Backend Unit | chat | only The Recipient Can Accept Or Reject And Only The Sender Can Withdraw | PASSED | 0.004 |
| DISCUSS-C2030C6AAD | Backend Unit | chat | direct Key Does Not Depend On Initiator | PASSED | 0.001 |
| DISCUSS-B53FA91C53 | Backend Unit | comment | list Does Not Load Comments When Post Read Is Denied | PASSED | 0.007 |
| DISCUSS-DA528618EB | Backend Unit | comment | list Returns Comments In Repository Order After Read Check | PASSED | 0.007 |
| DISCUSS-8FFACDDCEE | Backend Unit | comment | create Rejects Missing Post | PASSED | 0.334 |
| DISCUSS-81526287A5 | Backend Unit | comment | count All Returns Repository Count | PASSED | 0.003 |
| DISCUSS-E60F90E0C3 | Backend Unit | comment | author Delete Marks Comment Deleted And Hides Its Content | PASSED | 0.002 |
| DISCUSS-7623CD844E | Backend Unit | comment | vote Creates Current Users Vote(Vote Type)[1] | PASSED | 0.01 |
| DISCUSS-0A393E2071 | Backend Unit | comment | vote Creates Current Users Vote(Vote Type)[2] | PASSED | 0.005 |
| DISCUSS-1466D0533B | Backend Unit | comment | vote Changes Existing Vote Without Creating Another | PASSED | 0.003 |
| DISCUSS-646F136A14 | Backend Unit | comment | create Accepts Ten Thousand Character Boundary | PASSED | 0.005 |
| DISCUSS-C0C76A0300 | Backend Unit | comment | delete For Admin Returns False For Already Deleted Comment | PASSED | 0.004 |
| DISCUSS-1A4CBDE91A | Backend Unit | comment | delete By Non Author Requires Moderation And Preserves Content On Denial | PASSED | 0.005 |
| DISCUSS-AF702DE06B | Backend Unit | comment | create Rejects Content Over Ten Thousand Characters | PASSED | 0.002 |
| DISCUSS-18609350C8 | Backend Unit | comment | update Changes Authors Content After Permission Check | PASSED | 0.003 |
| DISCUSS-BD2B21FEF0 | Backend Unit | comment | delete For Admin Hides Visible Comment | PASSED | 0.003 |
| DISCUSS-115280B5E3 | Backend Unit | comment | create Reply Keeps Parent From The Same Post | PASSED | 0.006 |
| DISCUSS-D469FA2820 | Backend Unit | comment | rejects Editing Another Users Comment | PASSED | 0.008 |
| DISCUSS-0AB5B98346 | Backend Unit | comment | create Rejects Parent From Another Post Without Writing | PASSED | 0.008 |
| DISCUSS-E868F95BC8 | Backend Unit | comment | create Persists Trimmed Visible Comment And Enqueues Notification | PASSED | 0.012 |
| DISCUSS-9FACF41C78 | Backend Unit | comment | vote With Null Removes Current Users Vote | PASSED | 0.005 |
| DISCUSS-9FCC75D2D7 | Backend Unit | comment | create Rejects Blank Comment Without Attachments | PASSED | 0.005 |
| DISCUSS-DEBA019DB9 | Backend Unit | community | create Trims Inputs And Returns The Persisted Identity | PASSED | 0.007 |
| DISCUSS-D5156C7330 | Backend Unit | community | delete Translates Constraint Failure When Reference Appears After Precheck | PASSED | 0.01 |
| DISCUSS-A1FBE972AC | Backend Unit | community | create Translates Database Conflict After The Uniqueness Precheck | PASSED | 0.005 |
| DISCUSS-BD9FA0725E | Backend Unit | community | get Category By Id Returns Existing Category | PASSED | 0.002 |
| DISCUSS-FD58081064 | Backend Unit | community | update Excludes Its Own Identity From Duplicate Checks | PASSED | 0.002 |
| DISCUSS-2A0D3BE9B3 | Backend Unit | community | find All Returns Category Responses In Repository Name Order | PASSED | 0.011 |
| DISCUSS-F54F4C42A8 | Backend Unit | community | create Rejects Duplicate Slug Without Saving | PASSED | 0.002 |
| DISCUSS-CA05F61B5E | Backend Unit | community | update Rejects Missing Category Without Saving | PASSED | 0.003 |
| DISCUSS-B2A2F97FF5 | Backend Unit | community | create Rejects Duplicate Name Without Saving | PASSED | 0.002 |
| DISCUSS-C4BE315949 | Backend Unit | community | delete Rejects Category Referenced By Community | PASSED | 0.005 |
| DISCUSS-1F43442405 | Backend Unit | community | delete Removes An Unused Category And Flushes Constraints | PASSED | 0.001 |
| DISCUSS-C249D15186 | Backend Unit | community | get Category By Id Rejects Missing Category | PASSED | 0.001 |
| DISCUSS-E023F74435 | Backend Unit | community | require Comment Permission Allows Active Private Member | PASSED | 0.002 |
| DISCUSS-10D46664A7 | Backend Unit | community | require Comment Permission Rejects Inactive Private Member(Membership Status)[1] | PASSED | 0.003 |
| DISCUSS-31C112DBFC | Backend Unit | community | require Comment Permission Rejects Inactive Private Member(Membership Status)[2] | PASSED | 0.003 |
| DISCUSS-A4FA1EDF3B | Backend Unit | community | permits Active Staff To Moderate(Community Role)[1] | PASSED | 0.002 |
| DISCUSS-B727CBE55E | Backend Unit | community | permits Active Staff To Moderate(Community Role)[2] | PASSED | 0.001 |
| DISCUSS-C10F4081B0 | Backend Unit | community | rejects Banned Member Even In Public Community | PASSED | 0.001 |
| DISCUSS-D76950A73F | Backend Unit | community | require Moderator Or Owner Rejects Ordinary Member | PASSED | 0.004 |
| DISCUSS-2FD99C2482 | Backend Unit | community | allows Public Comment From Nonmember But Denies Private Comment | PASSED | 0.002 |
| DISCUSS-A30224721E | Backend Unit | community | require Owner Rejects Other Roles(Community Role)[1] | PASSED | 0.002 |
| DISCUSS-AC4278C91F | Backend Unit | community | require Owner Rejects Other Roles(Community Role)[2] | PASSED | 0.004 |
| DISCUSS-09654781D7 | Backend Unit | community | require Owner Allows Owner | PASSED | 0.002 |
| DISCUSS-A71A9949EE | Backend Unit | community | require Membership Rejects Missing Active Membership | PASSED | 0.002 |
| DISCUSS-183438093C | Backend Unit | community | require Comment Permission Rejects Anonymous User Before Looking Up Membership | PASSED | 0.001 |
| DISCUSS-31F958D581 | Backend Unit | community | require Membership Returns The Active Membership | PASSED | 0.001 |
| DISCUSS-78483167C8 | Backend Unit | community | require Comment Permission Rejects Inactive Community(Community Status)[1] | PASSED | 0.004 |
| DISCUSS-4ADA3B7098 | Backend Unit | community | update Info Preserves Omitted Fields | PASSED | 0.009 |
| DISCUSS-1EB77B3EA4 | Backend Unit | community | get Community Info By Community Rejects Missing Information | PASSED | 0.003 |
| DISCUSS-1FED2A8922 | Backend Unit | community | build Image Url Uses Public Storage Url For Existing Key | PASSED | 0.004 |
| DISCUSS-3B86D1929C | Backend Unit | community | resolve Rules Uses Default For Blank Input | PASSED | 0.003 |
| DISCUSS-6C03EC58CC | Backend Unit | community | update Info Changes Provided Description Rules Category And Visibility | PASSED | 0.004 |
| DISCUSS-0238F13AD1 | Backend Unit | community | build Image Url Returns Null For Missing Key Without Calling Storage | PASSED | 0.002 |
| DISCUSS-93C3A2B29B | Backend Unit | community | create Community Info Stores Category Trimmed Description And Default Rules | PASSED | 0.006 |
| DISCUSS-10FB866DFC | Backend Unit | community | leave Community Transfers Ownership To Moderator Before Ordinary Member | PASSED | 0.003 |
| DISCUSS-6F32C89E42 | Backend Unit | community | review Join Request Cannot Review An Already Closed Request | PASSED | 0.003 |
| DISCUSS-11070F5A4A | Backend Unit | community | join Community Creates Member When An Active Owner Exists | PASSED | 0.008 |
| DISCUSS-BC8A0FB9D4 | Backend Unit | community | join Community Reuses Pending Private Request Without Duplicate Notification | PASSED | 0.001 |
| DISCUSS-172D653120 | Backend Unit | community | join Community Assigns Owner When No Active Owner Exists | PASSED | 0.002 |
| DISCUSS-CBA55496BD | Backend Unit | community | join Community Reactivates Existing Membership And Clears Departure(Membership Status)[1] | PASSED | 0.002 |
| DISCUSS-64926817C3 | Backend Unit | community | join Community Reactivates Existing Membership And Clears Departure(Membership Status)[2] | PASSED | 0.002 |
| DISCUSS-867FD51E60 | Backend Unit | community | kick Member Cannot Remove Owner | PASSED | 0.003 |
| DISCUSS-1765F8DD1C | Backend Unit | community | leave Community Prevents Last Private Owner From Leaving | PASSED | 0.002 |
| DISCUSS-D9FA741E8F | Backend Unit | community | transfer Ownership Rejects Self Transfer Without Saving | PASSED | 0.005 |
| DISCUSS-3122D165C4 | Backend Unit | community | remove Moderator Rejects Ordinary Member | PASSED | 0.003 |
| DISCUSS-E74CAA2F40 | Backend Unit | community | remove Moderator Demotes To Member Without Changing Active Status | PASSED | 0.001 |
| DISCUSS-243898159B | Backend Unit | community | review Join Request Approves And Activates Applicant | PASSED | 0.004 |
| DISCUSS-2C06233DF9 | Backend Unit | community | count Active Members Returns Only The Active Count | PASSED | 0.003 |
| DISCUSS-B65C94FEE5 | Backend Unit | community | transfer Ownership Changes Owner And Keeps Previous Owner As Moderator | PASSED | 0.003 |
| DISCUSS-1DADF8EA57 | Backend Unit | community | appoint Moderator Promotes An Active Member | PASSED | 0.002 |
| DISCUSS-C8D57A2C1D | Backend Unit | community | get Active Role Returns The Persisted Role | PASSED | 0.001 |
| DISCUSS-C4B23B893B | Backend Unit | community | transfer Ownership Rejects Inactive Target Without Changing Owner(Membership Status)[1] | PASSED | 0.004 |
| DISCUSS-49D455B55C | Backend Unit | community | transfer Ownership Rejects Inactive Target Without Changing Owner(Membership Status)[2] | PASSED | 0.003 |
| DISCUSS-2D66D85E38 | Backend Unit | community | transfer Ownership Rejects Inactive Target Without Changing Owner(Membership Status)[3] | PASSED | 0.003 |
| DISCUSS-D606A550AB | Backend Unit | community | has Pending Join Request Is True For Pending Applicant | PASSED | 0.002 |
| DISCUSS-EF3F779BB5 | Backend Unit | community | get Community Members Preserves Role Filter And Pagination | PASSED | 0.003 |
| DISCUSS-DA83576451 | Backend Unit | community | get Active Role Returns Null Without Active Membership | PASSED | 0.001 |
| DISCUSS-FD3E791840 | Backend Unit | community | review Join Request Rejects Missing Request | PASSED | 0.002 |
| DISCUSS-E4C37F01E1 | Backend Unit | community | appoint Moderator Rejects Non Owner Before Resolving Target | PASSED | 0.003 |
| DISCUSS-3D81E5E764 | Backend Unit | community | review Join Request Does Not Approve Inactive Applicant(User Status)[1] | PASSED | 0.003 |
| DISCUSS-EEDB22AA4C | Backend Unit | community | review Join Request Does Not Approve Inactive Applicant(User Status)[2] | PASSED | 0.003 |
| DISCUSS-F9BD99844D | Backend Unit | community | review Join Request Does Not Approve Inactive Applicant(User Status)[3] | PASSED | 0.003 |
| DISCUSS-76B243EB7F | Backend Unit | community | has Pending Join Request Is False When No Pending Request Exists | PASSED | 0.002 |
| DISCUSS-B348CF7811 | Backend Unit | community | add Owner Creates An Active Owner With The Given Community And User | PASSED | 0.002 |
| DISCUSS-20E5CDF1CE | Backend Unit | community | join Community Rejects Banned Member Before Creating ARequest | PASSED | 0.003 |
| DISCUSS-9C38283B7E | Backend Unit | community | review Join Request Rejects Without Creating Membership | PASSED | 0.002 |
| DISCUSS-65645EB4F1 | Backend Unit | community | kick Member Marks Active Target Kicked | PASSED | 0.003 |
| DISCUSS-80AEA8DAF6 | Backend Unit | community | join Community Closes An Old Request When Community Is Now Public | PASSED | 0.003 |
| DISCUSS-B6972F4420 | Backend Unit | community | list Join Requests Rejects Public Community | PASSED | 0.007 |
| DISCUSS-5C8E4EFC81 | Backend Unit | community | leave Community Marks An Ordinary Member Left | PASSED | 0.002 |
| DISCUSS-55021598D1 | Backend Unit | community | list Join Requests Maps Pending Requests For Authorized Staff | PASSED | 0.003 |
| DISCUSS-80D148437E | Backend Unit | community | leave Community Rejects Missing Membership | PASSED | 0.003 |
| DISCUSS-E4425C4FA7 | Backend Unit | community | join Community Rejects Active Member Without Creating Another Membership | PASSED | 0.003 |
| DISCUSS-90E3FCB173 | Backend Unit | community | appoint Moderator Rejects An Owner Or Existing Moderator(Community Role)[1] | PASSED | 0.004 |
| DISCUSS-8673625CB4 | Backend Unit | community | appoint Moderator Rejects An Owner Or Existing Moderator(Community Role)[2] | PASSED | 0.002 |
| DISCUSS-FD46D3D92B | Backend Unit | community | join Community Creates Private Request Without Activating Membership | PASSED | 0.003 |
| DISCUSS-0889AF4F5F | Backend Unit | community | get Joined Communities Uses The Current User And Active Status | PASSED | 0.002 |
| DISCUSS-3AE33F219D | Backend Unit | community | resolve Uses Default For Missing Or Blank Rules(String)[1] | PASSED | 0.001 |
| DISCUSS-EE0DF50318 | Backend Unit | community | resolve Uses Default For Missing Or Blank Rules(String)[2] | PASSED | 0.001 |
| DISCUSS-50148180BC | Backend Unit | community | resolve Uses Default For Missing Or Blank Rules(String)[3] | PASSED | 0.0 |
| DISCUSS-A801D068A3 | Backend Unit | community | resolve Uses Default For Missing Or Blank Rules(String)[4] | PASSED | 0.002 |
| DISCUSS-0626064238 | Backend Unit | community | resolve Uses Default For Missing Or Blank Rules(String)[5] | PASSED | 0.002 |
| DISCUSS-47B3A01BF0 | Backend Unit | community | get Default Rules Provides Nonempty Normalized Markdown | PASSED | 0.002 |
| DISCUSS-AA81012226 | Backend Unit | community | resolve Preserves An Embedded Byte Order Mark | PASSED | 0.002 |
| DISCUSS-EDE752D431 | Backend Unit | community | resolve Normalizes Transport Artifacts And Preserves Markdown Whitespace | PASSED | 0.001 |
| DISCUSS-E8758D716C | Backend Unit | community | get All Communities Of Join Includes Membership Role In Preview | PASSED | 0.009 |
| DISCUSS-EAE6CA4995 | Backend Unit | community | update Status Rejects Null Before Accessing Repository | PASSED | 0.003 |
| DISCUSS-D16EFFD5D2 | Backend Unit | community | get Communities Supports Management Status And Visibility Filters | PASSED | 0.011 |
| DISCUSS-DB92FC5FF1 | Backend Unit | community | create Community Normalizes Name Defaults To Public And Creates Owner Membership | PASSED | 0.012 |
| DISCUSS-067008014D | Backend Unit | community | get All Communities With Spec Preserves Pagination And Maps Results | PASSED | 0.004 |
| DISCUSS-5446D60ADF | Backend Unit | community | get Communities By Category Slug Preserves Category And Active Filter | PASSED | 0.002 |
| DISCUSS-D4AF1D2657 | Backend Unit | community | get Community Members Requires Membership For Private Community | PASSED | 0.003 |
| DISCUSS-1851369755 | Backend Unit | community | get All Communities Returns Active Community Previews | PASSED | 0.005 |
| DISCUSS-F563C7F3E6 | Backend Unit | community | count All Returns Total Community Count | PASSED | 0.001 |
| DISCUSS-0174351185 | Backend Unit | community | update Status Locks Community And Notifies Owner When Banned | PASSED | 0.008 |
| DISCUSS-D80D5A49AD | Backend Unit | community | get Community Detail Conceals Locked Private Community From Non Owner | PASSED | 0.004 |
| DISCUSS-CC3BF4EE6F | Backend Unit | community | create Community Rejects Taken Name Before Saving | PASSED | 0.002 |
| DISCUSS-DAC163C8E1 | Backend Unit | community | create Community Translates Database Uniqueness Conflict | PASSED | 0.002 |
| DISCUSS-8D3122059F | Backend Unit | community | get Community Detail Shows Current Role And Pending Private Request | PASSED | 0.005 |
| DISCUSS-898CC84BB7 | Backend Unit | community | update Community Requires Owner And Returns Updated Information | PASSED | 0.003 |
| DISCUSS-C601DDF56E | Backend Unit | community | count By Status Returns Filtered Count | PASSED | 0.001 |
| DISCUSS-6BADA684E4 | Backend Unit | community | update Community Does Not Write When Owner Permission Is Denied | PASSED | 0.003 |
| DISCUSS-DFAAF760A2 | Backend Unit | community | search Communities Returns Mapped Page For Management Query | PASSED | 0.003 |
| DISCUSS-55F9819CBE | Backend Unit | community | update Status Is Idempotent Without Duplicate Notification | PASSED | 0.002 |
| DISCUSS-045D792182 | Backend Unit | community | get All Communities Of Owner Uses Current Account | PASSED | 0.003 |
| DISCUSS-6485E9CD12 | Backend Unit | community | get Community Detail By Id Supports Internal Lookup | PASSED | 0.002 |
| DISCUSS-6C8BAF4955 | Backend Unit | media | classifies Media By Bytes And Treats Html As ADownload | PASSED | 0.002 |
| DISCUSS-D1E969E721 | Backend Unit | media | delete Post Image After Commit Defers Object Deletion Until Commit Callback | PASSED | 0.006 |
| DISCUSS-94E7289EBD | Backend Unit | media | store Comment Image Registers Cleanup For An Uncommitted Upload | PASSED | 0.007 |
| DISCUSS-055B658E08 | Backend Unit | media | replacing Image Keeps Old Object Until Commit And Then Deletes It(Image Kind)[1] | PASSED | 0.013 |
| DISCUSS-D7DF90B054 | Backend Unit | media | replacing Image Keeps Old Object Until Commit And Then Deletes It(Image Kind)[2] | PASSED | 0.005 |
| DISCUSS-F6862D7726 | Backend Unit | media | replacing Image Keeps Old Object Until Commit And Then Deletes It(Image Kind)[3] | PASSED | 0.003 |
| DISCUSS-CB6F14B289 | Backend Unit | media | replacing Image Keeps Old Object Until Commit And Then Deletes It(Image Kind)[4] | PASSED | 0.005 |
| DISCUSS-539F609162 | Backend Unit | media | store Post Image Registers Cleanup For An Uncommitted Upload | PASSED | 0.002 |
| DISCUSS-8438EFE26C | Backend Unit | media | store Chat Image Registers Cleanup For An Uncommitted Upload | PASSED | 0.005 |
| DISCUSS-2A1A5ADCCB | Backend Unit | media | store Comment Video Registers Cleanup For An Uncommitted Upload | PASSED | 0.003 |
| DISCUSS-AE5122B023 | Backend Unit | media | store Post Video Registers Cleanup For An Uncommitted Upload | PASSED | 0.004 |
| DISCUSS-E46D85495E | Backend Unit | media | replacing Image Deletes New Object On Rollback And Preserves Old Object(Image Kind)[1] | PASSED | 0.003 |
| DISCUSS-D5AA8FAC38 | Backend Unit | media | replacing Image Deletes New Object On Rollback And Preserves Old Object(Image Kind)[2] | PASSED | 0.002 |
| DISCUSS-712DD7266A | Backend Unit | media | replacing Image Deletes New Object On Rollback And Preserves Old Object(Image Kind)[3] | PASSED | 0.003 |
| DISCUSS-E00A229835 | Backend Unit | media | replacing Image Deletes New Object On Rollback And Preserves Old Object(Image Kind)[4] | PASSED | 0.002 |
| DISCUSS-060F25B1DA | Backend Unit | media | validate Comment Media Preserves Validation Error Without Registering Cleanup | PASSED | 0.003 |
| DISCUSS-431B40B130 | Backend Unit | media | store Post Image Translates Upload Failure After Reserving Object | PASSED | 0.204 |
| DISCUSS-BDA4252E69 | Backend Unit | media | rejects Corrupt Image Before Calling Storage | PASSED | 0.007 |
| DISCUSS-10B8AA2DBD | Backend Unit | media | resizes Avatar And Uses Real Image Format For Object Key | PASSED | 0.319 |
| DISCUSS-5349BC8F80 | Backend Unit | media | validate Comment Media Rejects Empty Video Without Calling Storage | PASSED | 0.003 |
| DISCUSS-E6759F7DF3 | Backend Unit | media | store Comment Video Accepts File Type Box And Uses Private Headers | PASSED | 0.006 |
| DISCUSS-6209F941D6 | Backend Unit | media | store Post Image Reserves Object Before Upload And Uses Post Prefix | PASSED | 0.007 |
| DISCUSS-4432D6A56F | Backend Unit | media | store Chat Image Uses Private Cache And Inline Content Disposition | PASSED | 0.017 |
| DISCUSS-B9442152FB | Backend Unit | media | rejects Video Without Mp4Header Before Uploading | PASSED | 0.002 |
| DISCUSS-0EC08D0F46 | Backend Unit | media | reserves Comment Object Before Upload And Marks It Private | PASSED | 0.013 |
| DISCUSS-C4093315C9 | Backend Unit | media | safe Delete Attempts Object Removal And Tolerates Storage Failure | PASSED | 0.016 |
| DISCUSS-47BABAAB17 | Backend Unit | notification | update New Post Notification Preference Rejects Nonmember Before Writing | PASSED | 0.003 |
| DISCUSS-44CCFA5D6C | Backend Unit | notification | update New Post Notification Preference Writes The Current User Community Pair(boolean)[1] | PASSED | 0.003 |
| DISCUSS-38DE506345 | Backend Unit | notification | update New Post Notification Preference Writes The Current User Community Pair(boolean)[2] | PASSED | 0.003 |
| DISCUSS-EE84EA63F8 | Backend Unit | notification | is New Post Notification Enabled Defaults To True For An Active Member | PASSED | 0.004 |
| DISCUSS-A2FAFE99F9 | Backend Unit | notification | is New Post Notification Enabled Returns The Stored Preference(boolean)[1] | PASSED | 0.053 |
| DISCUSS-A234767FE0 | Backend Unit | notification | is New Post Notification Enabled Returns The Stored Preference(boolean)[2] | PASSED | 0.004 |
| DISCUSS-CB598598D9 | Backend Unit | notification | records Storage Failure And Stops Retrying At Attempt Limit(int, Outbox Status)[1] | PASSED | 0.032 |
| DISCUSS-B0992764F8 | Backend Unit | notification | records Storage Failure And Stops Retrying At Attempt Limit(int, Outbox Status)[2] | PASSED | 0.007 |
| DISCUSS-4399A29DEF | Backend Unit | notification | completes Legacy Chat Event Without Creating Notification | PASSED | 0.004 |
| DISCUSS-D292E9B0D4 | Backend Unit | notification | delivers To Reporter And Does Not Send Completed Event Again | PASSED | 0.006 |
| DISCUSS-1657D8D95A | Backend Unit | notification | mark All Notifications As Read Targets Only Current Recipient | PASSED | 0.001 |
| DISCUSS-BB55AA0121 | Backend Unit | notification | get Current User Notifications Filters Legacy Chat And Sorts Newest First(boolean)[1] | PASSED | 0.01 |
| DISCUSS-E287A7DA51 | Backend Unit | notification | get Current User Notifications Filters Legacy Chat And Sorts Newest First(boolean)[2] | PASSED | 0.005 |
| DISCUSS-92B31E04A5 | Backend Unit | notification | marking An Already Read Notification Is Idempotent For Its Recipient | PASSED | 0.001 |
| DISCUSS-22B78DCD60 | Backend Unit | notification | get Current User Notification Summary Excludes Legacy Chat Even Without Caller Exclusions | PASSED | 0.058 |
| DISCUSS-08521385CB | Backend Unit | notification | mark Notification As Read Returns True For Newly Read Notification | PASSED | 0.004 |
| DISCUSS-84C8622FCE | Backend Unit | notification | delete Current User Read Notifications Targets Only Current Recipient | PASSED | 0.002 |
| DISCUSS-EE3D4A00A1 | Backend Unit | notification | cannot Mark Read When Notification Does Not Belong To Recipient | PASSED | 0.004 |
| DISCUSS-926F1398CC | Backend Unit | post | find Attachments Returns Repository Display Order | PASSED | 0.004 |
| DISCUSS-C7078C68BC | Backend Unit | post | save Attachments Persists Request Order And Captions | PASSED | 0.009 |
| DISCUSS-B80E97ECC4 | Backend Unit | post | rejects Unmapped Markdown Image And Duplicate File Index | PASSED | 0.009 |
| DISCUSS-0C1AE41BD4 | Backend Unit | post | save Attachments Rejects Object Already Referenced By Another Attachment | PASSED | 0.004 |
| DISCUSS-9F5CAF955E | Backend Unit | post | rejects An Existing Photo From Another Post | PASSED | 0.002 |
| DISCUSS-33ED1EC183 | Backend Unit | post | store New Images Replaces Local Media Reference With Stored Key(Media Type)[1] | PASSED | 0.006 |
| DISCUSS-4BCEFECDFA | Backend Unit | post | store New Images Replaces Local Media Reference With Stored Key(Media Type)[2] | PASSED | 0.005 |
| DISCUSS-37FE56E9C2 | Backend Unit | post | accepts Owned Photo References And Their Markdown Tokens | PASSED | 0.001 |
| DISCUSS-792EE5DF65 | Backend Unit | post | replace Attachments Schedules Deletion Only For Removed Objects | PASSED | 0.005 |
| DISCUSS-0E4FD2E971 | Backend Unit | post | image Keys Returns Empty For Missing Content(String)[1] | PASSED | 0.004 |
| DISCUSS-5D6F51F636 | Backend Unit | post | image Keys Returns Empty For Missing Content(String)[2] | PASSED | 0.001 |
| DISCUSS-8DF9E542A4 | Backend Unit | post | replace Image Keys Changes Only Mapped Tokens And Preserves Surrounding Markdown | PASSED | 0.003 |
| DISCUSS-84B1E986D2 | Backend Unit | post | image Keys Rejects Twenty One Distinct Images | PASSED | 0.003 |
| DISCUSS-4FFE037810 | Backend Unit | post | image Keys Accepts Twenty Distinct Images | PASSED | 0.001 |
| DISCUSS-6BFEB9C7F2 | Backend Unit | post | replace Image Keys Preserves Null Content | PASSED | 0.002 |
| DISCUSS-ECD55D9308 | Backend Unit | post | image Keys Deduplicates Managed Keys In First Appearance Order | PASSED | 0.001 |
| DISCUSS-E405713004 | Backend Unit | post | image Keys Ignores Ordinary Remote Image Urls | PASSED | 0.002 |
| DISCUSS-417C52A856 | Backend Unit | post | replace Image Keys Treats Replacement Metacharacters Literally | PASSED | 0.001 |
| DISCUSS-16419861E7 | Backend Unit | post | list Trash Returns Restore Eligibility And Stable Deletion Order | PASSED | 0.007 |
| DISCUSS-CD8FFC39DF | Backend Unit | post | list Builds Feed For Current Viewer And Maps Responses | PASSED | 0.013 |
| DISCUSS-C7A335ADDC | Backend Unit | post | get Post Checks Read Permission Before Returning Response | PASSED | 0.002 |
| DISCUSS-DEFE5AECD7 | Backend Unit | post | list For Admin Uses Normalized Community And Management Filters | PASSED | 0.004 |
| DISCUSS-A0FB8E5814 | Backend Unit | post | get For Admin Returns Post Without Published Only Restriction | PASSED | 0.006 |
| DISCUSS-43595D5460 | Backend Unit | post | list Rejects Private Community Feed Without Membership Before Querying Posts | PASSED | 0.003 |
| DISCUSS-88F1B93959 | Backend Unit | post | list Saved Scopes Specification To Current Account And Search | PASSED | 0.004 |
| DISCUSS-CE0D9CF720 | Backend Unit | post | count All Returns Total Post Count | PASSED | 0.002 |
| DISCUSS-CC3063CA98 | Backend Unit | post | delete Post By Author Creates Personal Trash Entry | PASSED | 0.449 |
| DISCUSS-1790C52862 | Backend Unit | post | vote With Null Deletes Existing Vote | PASSED | 0.005 |
| DISCUSS-5855CDBDC6 | Backend Unit | post | restore Post Rejects Ineligible User Without Changing Trash | PASSED | 0.012 |
| DISCUSS-C5757A62DE | Backend Unit | post | save Post False Removes Existing Saved Entry | PASSED | 0.005 |
| DISCUSS-A7B8E5B337 | Backend Unit | post | denied Moderator Permission Leaves Post Unchanged | PASSED | 0.009 |
| DISCUSS-A007491CE9 | Backend Unit | post | delete For Admin Marks Moderation Removal | PASSED | 0.005 |
| DISCUSS-C5D67EAA4D | Backend Unit | post | update Post Preserves Community And Updates Content And Attachments | PASSED | 0.012 |
| DISCUSS-3EF8F48E49 | Backend Unit | post | vote With Null Is Idempotent When No Vote Exists | PASSED | 0.007 |
| DISCUSS-2CC009683A | Backend Unit | post | update Post Rejects Community Change Before Touching Attachments | PASSED | 0.006 |
| DISCUSS-028672B594 | Backend Unit | post | create Post Stops Before Saving When Membership Is Denied | PASSED | 0.011 |
| DISCUSS-3D8CE6CFA5 | Backend Unit | post | vote Changes Existing Vote Without Inserting Duplicate | PASSED | 0.008 |
| DISCUSS-044A759595 | Backend Unit | post | pins And Unpins After Checking Read And Moderation Permissions | PASSED | 0.007 |
| DISCUSS-693F037248 | Backend Unit | post | delete For Admin Does Not Overwrite Existing Trash Metadata | PASSED | 0.003 |
| DISCUSS-B168B7C4B3 | Backend Unit | post | restore Post Restores Eligible Authors Trash And Clears Deletion Metadata | PASSED | 0.01 |
| DISCUSS-219018B685 | Backend Unit | post | delete Post Denied Moderator Permission Leaves Published Post Unchanged | PASSED | 0.005 |
| DISCUSS-171DFB5733 | Backend Unit | post | save Post Creates Saved Entry For Current User | PASSED | 0.012 |
| DISCUSS-C9E0EC36EC | Backend Unit | post | delete Post By Moderator Records The Previous Status | PASSED | 0.006 |
| DISCUSS-A7C146F32B | Backend Unit | post | vote Creates Current Users First Vote(Vote Type)[1] | PASSED | 0.007 |
| DISCUSS-66138343B4 | Backend Unit | post | vote Creates Current Users First Vote(Vote Type)[2] | PASSED | 0.012 |
| DISCUSS-D1A6E34499 | Backend Unit | post | create Post Rejects Unsupported Types(Post Type)[1] | PASSED | 0.01 |
| DISCUSS-954F2E4D76 | Backend Unit | post | create Post Rejects Empty Content Before Writing | PASSED | 0.006 |
| DISCUSS-EA69D944CD | Backend Unit | post | restore For Admin Rejects Removal From Inactive Community | PASSED | 0.009 |
| DISCUSS-788F064A34 | Backend Unit | post | save Post Does Not Duplicate Existing Saved Entry | PASSED | 0.006 |
| DISCUSS-EF6DFA6699 | Backend Unit | post | restore For Admin Rejects Ordinary Published Post | PASSED | 0.007 |
| DISCUSS-C243933822 | Backend Unit | post | restore For Admin Restores The State Before Moderation Removal | PASSED | 0.005 |
| DISCUSS-75CDA3FB81 | Backend Unit | post | create Post Publishes Trimmed Title And Queues Notification | PASSED | 0.012 |
| DISCUSS-68043C2E5C | Backend Unit | report | community Review Cannot Handle Reports About The Community Itself | PASSED | 0.342 |
| DISCUSS-D836E26557 | Backend Unit | report | get Detail Maps Stored Report And Target Identity | PASSED | 0.013 |
| DISCUSS-F9DCE67275 | Backend Unit | report | review For Community Persists Staff Decision And Records Audit | PASSED | 0.006 |
| DISCUSS-5CA5F7B44B | Backend Unit | report | review For Community Rejects Report From Another Community | PASSED | 0.009 |
| DISCUSS-5F60F4F02F | Backend Unit | report | list Messages Returns Empty When ACommunity Filter Cannot Apply To Messages | PASSED | 0.007 |
| DISCUSS-5178BA6413 | Backend Unit | report | requires Moderator Or Owner And Rejects Blank Decision Note Before Accessing Report | PASSED | 0.011 |
| DISCUSS-933A9D1EBD | Backend Unit | report | get Target Returns Captured Message Evidence And Audits Access | PASSED | 0.012 |
| DISCUSS-93554E61E0 | Backend Unit | report | review Records Decision Actor And Trimmed Note And Notifies Reporter(Report Status)[1] | PASSED | 0.006 |
| DISCUSS-ECE1B38363 | Backend Unit | report | review Records Decision Actor And Trimmed Note And Notifies Reporter(Report Status)[2] | PASSED | 0.017 |
| DISCUSS-902AA7F336 | Backend Unit | report | review Rejects Already Handled Report Without Overwriting Decision | PASSED | 0.008 |
| DISCUSS-38C2DCE29D | Backend Unit | report | create Persists Pending Report For Each Target And Queues Notification(Report Target Type)[1] | PASSED | 0.023 |
| DISCUSS-D6BEE5F624 | Backend Unit | report | create Persists Pending Report For Each Target And Queues Notification(Report Target Type)[2] | PASSED | 0.015 |
| DISCUSS-A7435B853B | Backend Unit | report | create Persists Pending Report For Each Target And Queues Notification(Report Target Type)[3] | PASSED | 0.01 |
| DISCUSS-C7B613D999 | Backend Unit | report | create Persists Pending Report For Each Target And Queues Notification(Report Target Type)[4] | PASSED | 0.009 |
| DISCUSS-DDD34D099D | Backend Unit | report | create Rejects Duplicate Pending Report Without Saving Or Notifying(Report Target Type)[1] | PASSED | 0.007 |
| DISCUSS-711768D331 | Backend Unit | report | create Rejects Duplicate Pending Report Without Saving Or Notifying(Report Target Type)[2] | PASSED | 0.004 |
| DISCUSS-28BE0ACDC4 | Backend Unit | report | create Rejects Duplicate Pending Report Without Saving Or Notifying(Report Target Type)[3] | PASSED | 0.006 |
| DISCUSS-CA626975B1 | Backend Unit | report | create Rejects Duplicate Pending Report Without Saving Or Notifying(Report Target Type)[4] | PASSED | 0.008 |
| DISCUSS-B3DFDC904A | Backend Unit | report | list Mine Restricts Results To Current Reporter And Requested Status(Report Target Type)[1] | PASSED | 0.009 |
| DISCUSS-6096581751 | Backend Unit | report | list Mine Restricts Results To Current Reporter And Requested Status(Report Target Type)[2] | PASSED | 0.004 |
| DISCUSS-2942282B0A | Backend Unit | report | list Mine Restricts Results To Current Reporter And Requested Status(Report Target Type)[3] | PASSED | 0.006 |
| DISCUSS-11467B76F1 | Backend Unit | report | list Mine Restricts Results To Current Reporter And Requested Status(Report Target Type)[4] | PASSED | 0.008 |
| DISCUSS-5C6116893C | Backend Unit | user | get By Username Handles Missing Profile Without Inventing Fields | PASSED | 0.051 |
| DISCUSS-BC64C94EB6 | Backend Unit | user | get By Username Shows Only Explicitly Enabled Personal Fields | PASSED | 0.029 |
| DISCUSS-A81F7807ED | Backend Unit | user | get By Id Hides Personal Fields When Privacy Settings Are Missing | PASSED | 0.02 |
| DISCUSS-F8D3C852B5 | Backend Unit | user | create Default Privacy Creates Settings For Given Account | PASSED | 0.034 |
| DISCUSS-67F835D902 | Backend Unit | user | partial Update Preserves Other Preference | PASSED | 0.033 |
| DISCUSS-500722AB3C | Backend Unit | user | empty Update Returns Defaults Without Writing Settings | PASSED | 0.008 |
| DISCUSS-D804F8379B | Backend Unit | user | get My Profile Builds Current Account Response When Optional Rows Are Missing | PASSED | 0.017 |
| DISCUSS-285F432277 | Backend Unit | user | update My Profile Creates Missing Profile And Privacy For Current User | PASSED | 0.085 |
| DISCUSS-96CF3AAFB3 | Backend Unit | user | create Profile Associates Display Name With Given User | PASSED | 0.005 |
| DISCUSS-B1A6615105 | Backend Unit | user | update My Profile Applies Provided Fields And Preserves Omitted Fields | PASSED | 0.025 |
| DISCUSS-253E793C32 | Backend Unit | user | upsert Display Name Creates Missing Profile | PASSED | 0.018 |
| DISCUSS-00725B0F17 | Backend Unit | user | upsert Display Name Updates Existing Profile | PASSED | 0.005 |
| DISCUSS-03C50D5842 | Backend Unit | user | create Profile If Absent Creates Missing Profile | PASSED | 0.012 |
| DISCUSS-CA8B186931 | Backend Unit | user | create Profile If Absent Preserves Existing Display Name | PASSED | 0.004 |
| DISCUSS-124B07A641 | Backend Unit | user | get Thresholds Returns Administrator Configured Ranks | PASSED | 0.035 |
| DISCUSS-5E139E70AF | Backend Unit | user | get Thresholds Uses Default Ranks When Settings Are Missing | PASSED | 0.024 |
| DISCUSS-7F53701D81 | Backend Unit | user | combines Weighted Post And Comment Votes | PASSED | 0.008 |
| DISCUSS-C39AED1315 | Backend Unit | user | applies Rank At Default Boundaries(long, Rank, boolean)[1] | PASSED | 0.008 |
| DISCUSS-C305231C6B | Backend Unit | user | applies Rank At Default Boundaries(long, Rank, boolean)[2] | PASSED | 0.006 |
| DISCUSS-2516ADA4A4 | Backend Unit | user | applies Rank At Default Boundaries(long, Rank, boolean)[3] | PASSED | 0.009 |
| DISCUSS-CCCFB78EAF | Backend Unit | user | applies Rank At Default Boundaries(long, Rank, boolean)[4] | PASSED | 0.002 |
| DISCUSS-AB100322F3 | Backend Unit | user | search Returns Empty Without Database Lookup For Blank Query(String)[1] | PASSED | 0.022 |
| DISCUSS-3A405D8B28 | Backend Unit | user | search Returns Empty Without Database Lookup For Blank Query(String)[2] | PASSED | 0.008 |
| DISCUSS-8948AFF9E7 | Backend Unit | user | search Returns Empty Without Database Lookup For Blank Query(String)[3] | PASSED | 0.01 |
| DISCUSS-27683C1AF6 | Backend Unit | user | search Returns Empty Without Database Lookup For Blank Query(String)[4] | PASSED | 0.007 |
| DISCUSS-D9A5724B19 | Backend Unit | user | search Returns Profile Display Name Bio And Public Avatar | PASSED | 0.022 |
| DISCUSS-B4D50F3237 | Backend Unit | user | search Uses Username When Profile Is Missing | PASSED | 0.009 |
| DISCUSS-539CAE15F8 | Backend Unit | user | get By Username Rejects Missing Account | PASSED | 0.028 |
| DISCUSS-031E55DEB5 | Backend Unit | user | find For Management Returns Requested Page | PASSED | 0.085 |
| DISCUSS-8BE078CB42 | Backend Unit | user | get Current User Resolves Active Authenticated Account | PASSED | 0.021 |
| DISCUSS-074EC77932 | Backend Unit | user | update Status Changes And Persists Account | PASSED | 0.041 |
| DISCUSS-C0A50008C0 | Backend Unit | user | get Active By Username Returns Active Account | PASSED | 0.012 |
| DISCUSS-54D2ED439C | Backend Unit | user | count All Returns Total Account Count | PASSED | 0.007 |
| DISCUSS-17CBF48ADA | Backend Unit | user | count By Status Returns Filtered Account Count | PASSED | 0.028 |
| DISCUSS-2E11179252 | Backend Unit | user | get By Id Returns Account | PASSED | 0.02 |
| DISCUSS-9B308B8F35 | Backend Unit | user | get Current User Rejects Missing Authentication | PASSED | 0.013 |
| DISCUSS-1554D3D411 | Backend Unit | user | require Status Rejects Account In Different State | PASSED | 0.018 |
| DISCUSS-61BD3FE408 | Backend Unit | validator | should Attach Mismatch To Confirmation Field | PASSED | 0.864 |
| DISCUSS-57CB609ABB | Backend Unit | validator | should Accept Matching Passwords Or Defer Missing Fields To Required Validation(String, String)[1] | PASSED | 0.007 |
| DISCUSS-41C2739540 | Backend Unit | validator | should Accept Matching Passwords Or Defer Missing Fields To Required Validation(String, String)[2] | PASSED | 0.003 |
| DISCUSS-A62C5E5670 | Backend Unit | validator | should Accept Matching Passwords Or Defer Missing Fields To Required Validation(String, String)[3] | PASSED | 0.012 |
| DISCUSS-250E21A215 | Backend Unit | validator | should Allow Username Without An Active Account | PASSED | 0.016 |
| DISCUSS-D555DA94CC | Backend Unit | validator | should Delegate Missing Value Validation Without Querying Database(String)[1] | PASSED | 0.004 |
| DISCUSS-BCBF2045B5 | Backend Unit | validator | should Delegate Missing Value Validation Without Querying Database(String)[2] | PASSED | 0.001 |
| DISCUSS-ED63BF5C1A | Backend Unit | validator | should Delegate Missing Value Validation Without Querying Database(String)[3] | PASSED | 0.001 |
| DISCUSS-88C893B9AC | Backend Unit | validator | should Delegate Missing Value Validation Without Querying Database(String)[4] | PASSED | 0.001 |
| DISCUSS-73693A0DA4 | Backend Unit | validator | should Reject Active Username After Trimming | PASSED | 0.006 |
| DISCUSS-58E57C08CC | Backend Integration | admin | reports Statistics Only To Admins | PASSED | 1.492 |
| DISCUSS-A32FB9ADC5 | Backend Integration | admin | filters Audit Entries By Actor And Action | PASSED | 0.359 |
| DISCUSS-3A56E40ADB | Backend Integration | admin | admin Can List Update And Delete Category | PASSED | 0.568 |
| DISCUSS-F5901A7114 | Backend Integration | admin | invalid Category Slug Returns Field Validation Error And Does Not Persist | PASSED | 0.088 |
| DISCUSS-16D0E67754 | Backend Integration | admin | admin Can Create Category And Duplicate Slug Is Rejected | PASSED | 0.088 |
| DISCUSS-F32B1D5D8D | Backend Integration | admin | referenced Category Cannot Be Deleted And Community Reference Is Preserved | PASSED | 0.12 |
| DISCUSS-B9C9FC21DC | Backend Integration | admin | admin Can Filter Search And Open Communities | PASSED | 0.21 |
| DISCUSS-F92642A7E5 | Backend Integration | admin | admin Can Lock And Unlock Community | PASSED | 0.21 |
| DISCUSS-6781098E45 | Backend Integration | admin | admin Can Filter Search And Open Posts | PASSED | 0.417 |
| DISCUSS-4158099DCC | Backend Integration | admin | post Removed By Admin Can Only Be Restored Through Admin Api | PASSED | 0.193 |
| DISCUSS-94C55F65BC | Backend Integration | admin | lists Opens And Moderates Reports | PASSED | 0.544 |
| DISCUSS-E4F8BEBE85 | Backend Integration | admin | admin Can Update Strictly Increasing Reputation Thresholds | PASSED | 0.128 |
| DISCUSS-224093CAB2 | Backend Integration | admin | admin Only User Lock Writes Audit Entry | PASSED | 0.089 |
| DISCUSS-C520026FDF | Backend Integration | admin | admin Can List Search Open And Unlock Users | PASSED | 0.17 |
| DISCUSS-6B240A6FAB | Backend Integration | auth | resets Password With Single Use Cookie And Revokes Previous Sessions | PASSED | 1.281 |
| DISCUSS-F41A1C59C6 | Backend Integration | auth | rotates Refresh Token And Revokes Only Its Session On Reuse | PASSED | 0.447 |
| DISCUSS-36759983A1 | Backend Integration | auth | registers Resends Otp Verifies Email And Logs In | PASSED | 0.466 |
| DISCUSS-C5A8CA9EC3 | Backend Integration | auth | rejects Invalid Registration Before Creating Account Or Sending Otp | PASSED | 0.039 |
| DISCUSS-E29FCABA35 | Backend Integration | auth | rejects Login Without Issuing Session(User Status, String, int, String)[1] | PASSED | 0.281 |
| DISCUSS-E304E10B64 | Backend Integration | auth | rejects Login Without Issuing Session(User Status, String, int, String)[2] | PASSED | 0.225 |
| DISCUSS-FF23DD626C | Backend Integration | auth | rejects Login Without Issuing Session(User Status, String, int, String)[3] | PASSED | 0.219 |
| DISCUSS-8EB4DFAF69 | Backend Integration | auth | requires Authentication And Rejects Revoking Another Users Session | PASSED | 0.511 |
| DISCUSS-8138B84D5C | Backend Integration | auth | signs In With Google And Rejects Unknown Provider | PASSED | 0.06 |
| DISCUSS-AF6B378422 | Backend Integration | auth | rejects Missing Refresh Token And An Access Token In Its Place | PASSED | 0.218 |
| DISCUSS-784354B48F | Backend Integration | auth | logout Clears Cookies And Revokes Session | PASSED | 0.242 |
| DISCUSS-21CE47A203 | Backend Integration | auth | changes Password After Authenticated Otp Verification | PASSED | 0.585 |
| DISCUSS-01E1834F4F | Backend Integration | chat | allows Replies To Conversations With Legacy Request Statuses(Status)[1] | PASSED | 0.252 |
| DISCUSS-7E6854B6F5 | Backend Integration | chat | allows Replies To Conversations With Legacy Request Statuses(Status)[2] | PASSED | 0.171 |
| DISCUSS-B010993DE6 | Backend Integration | chat | allows Replies To Conversations With Legacy Request Statuses(Status)[3] | PASSED | 0.152 |
| DISCUSS-CB723A5B9D | Backend Integration | chat | web Socket Requires Authentication | PASSED | 0.012 |
| DISCUSS-85754FAA51 | Backend Integration | chat | rejects Inactive Participants And Rejecting Open Conversations | PASSED | 0.192 |
| DISCUSS-27179579EE | Backend Integration | chat | authorizes Media And Report Evidence Separately | PASSED | 0.322 |
| DISCUSS-3C89670482 | Backend Integration | chat | enforces Participants And Status And Keeps Read Receipts | PASSED | 0.628 |
| DISCUSS-EFEE94A712 | Backend Integration | chat | edits Replies And Reactions Without Crossing Conversation Boundaries | PASSED | 0.391 |
| DISCUSS-E43E56844E | Backend Integration | chat | web Socket Delivers Committed Changes And Cleans Up On Close | PASSED | 0.267 |
| DISCUSS-E4FA398094 | Backend Integration | chat | serializes Concurrent Retries With The Same Client Id | PASSED | 0.141 |
| DISCUSS-8F9A19FADC | Backend Integration | chat | respects Privacy And Block Directions | PASSED | 0.21 |
| DISCUSS-684D0CA01D | Backend Integration | comment | reply Must Belong To The Same Post | PASSED | 0.132 |
| DISCUSS-D4957F1196 | Backend Integration | comment | comment Author Can Edit And Delete But Another User Cannot Edit | PASSED | 0.085 |
| DISCUSS-D88B199F02 | Backend Integration | comment | accepts Multipart Comment With Attachment(String, String)[1] | PASSED | 0.062 |
| DISCUSS-2A795F9DB1 | Backend Integration | comment | accepts Multipart Comment With Attachment(String, String)[2] | PASSED | 0.045 |
| DISCUSS-FBEF209443 | Backend Integration | comment | updates And Removes Current Users Comment Vote | PASSED | 0.064 |
| DISCUSS-7C029B4D3A | Backend Integration | comment | lists Only Comments From The Requested Post And Honors Community Privacy | PASSED | 0.077 |
| DISCUSS-2CD6FBF98D | Backend Integration | community | returns Persisted Category To Signed In User | PASSED | 0.021 |
| DISCUSS-C87001EDF8 | Backend Integration | community | returns Community Details Default Rules And Filtered Members | PASSED | 0.059 |
| DISCUSS-EC5E8BD10F | Backend Integration | community | avatar And Banner Routes Pass Image And Community Name To Image Service | PASSED | 0.049 |
| DISCUSS-63F98BD552 | Backend Integration | community | creating Community Makes Creator Owner And Only Staff Can Edit It | PASSED | 0.083 |
| DISCUSS-79B961738A | Backend Integration | community | cannot Review ARequest Belonging To Another Community | PASSED | 0.066 |
| DISCUSS-8FF28F50C0 | Backend Integration | community | last Private Owner Cannot Leave And Ownership Remains Persisted | PASSED | 0.045 |
| DISCUSS-4A13FC1F99 | Backend Integration | community | private Join Waits For Staff Approval And Enqueues Notifications | PASSED | 0.103 |
| DISCUSS-50FF7CE0D6 | Backend Integration | community | supports Voluntary Departure And Removal By Owner | PASSED | 0.065 |
| DISCUSS-32961C77FB | Backend Integration | community | banned User Cannot Create Private Join Request Or Notification | PASSED | 0.05 |
| DISCUSS-33CB7115CA | Backend Integration | community | public Join Creates Active Membership | PASSED | 0.032 |
| DISCUSS-B260E1DF24 | Backend Integration | community | first New Member Becomes Owner After The Last Owner Leaves | PASSED | 0.049 |
| DISCUSS-A02334AD7B | Backend Integration | community | owner Manages Moderator And Transfers Ownership | PASSED | 0.071 |
| DISCUSS-EB8326AE4A | Backend Integration | community | exposes Join Queue Only To Staff | PASSED | 0.054 |
| DISCUSS-B46E71510F | Backend Integration | community | rejecting Private Join Request Persists Reviewer Without Creating Membership | PASSED | 0.04 |
| DISCUSS-2CF9FB3DDA | Backend Integration | community | applies Category And Name Filters To Public Explore Requests | PASSED | 0.285 |
| DISCUSS-331472D715 | Backend Integration | notification | community Notification Preference Is Private To Each Member | PASSED | 0.212 |
| DISCUSS-1141AF1367 | Backend Integration | notification | marking And Clearing Read Notifications Is Scoped To Recipient | PASSED | 0.073 |
| DISCUSS-99E46140C7 | Backend Integration | notification | unread List Excludes Read Notifications And Other Recipients | PASSED | 0.069 |
| DISCUSS-6A70C8E91B | Backend Integration | notification | summary Changes When ANew Notification Replaces The Unread Count Of An Older One | PASSED | 0.032 |
| DISCUSS-71B0E055D8 | Backend Integration | post | author Can Edit Post By Json And Multipart And Outsider Cannot | PASSED | 0.132 |
| DISCUSS-700DC22637 | Backend Integration | post | post Validation Rejects Missing Title | PASSED | 0.022 |
| DISCUSS-AA7D8745B5 | Backend Integration | post | changes And Removes Vote And Finds Post Through Search | PASSED | 0.114 |
| DISCUSS-FFD46CF972 | Backend Integration | post | private Post Is Hidden From Nonmembers And Author Can Restore Own Deletion | PASSED | 0.193 |
| DISCUSS-1CCA98C849 | Backend Integration | post | creates Multipart Post And Returns Persisted Image Key | PASSED | 0.091 |
| DISCUSS-41D1A911B2 | Backend Integration | post | only Community Staff Can Pin And Unpin Post | PASSED | 0.07 |
| DISCUSS-767600ADE9 | Backend Integration | post | creates Video Only Post And Persists Video Attachment | PASSED | 0.036 |
| DISCUSS-8625EB3EB9 | Backend Integration | post | lists Saved And Trashed Posts Only For The Current User | PASSED | 0.124 |
| DISCUSS-E83315AFDC | Backend Integration | post | shows Saved Posts In Save Order Across Pages | PASSED | 0.127 |
| DISCUSS-93EB37EA03 | Backend Integration | post | limits Feeds To Requested Author Or Community | PASSED | 0.073 |
| DISCUSS-803D5B9B60 | Backend Integration | report | lists Personal And Community Reports And Supports Rejection(String)[1] | PASSED | 0.161 |
| DISCUSS-2B4EB08E8E | Backend Integration | report | lists Personal And Community Reports And Supports Rejection(String)[2] | PASSED | 0.093 |
| DISCUSS-601DB364B6 | Backend Integration | report | owner Can Resolve Report And Member Cannot(String)[1] | PASSED | 0.077 |
| DISCUSS-0FBD636068 | Backend Integration | report | owner Can Resolve Report And Member Cannot(String)[2] | PASSED | 0.062 |
| DISCUSS-BEC12B6AAE | Backend Integration | user | privacy Requires Sign In And Persists Only Current Users Settings | PASSED | 0.042 |
| DISCUSS-F39A452CD9 | Backend Integration | user | serves Public Profile And Only Lists Current Users Communities | PASSED | 0.081 |
| DISCUSS-3CDA7C09D1 | Backend Integration | user | avatar And Banner Endpoints Accept Multipart For The Current User | PASSED | 0.08 |
| DISCUSS-11EE6501B1 | Backend Integration | user | profile Edit Is Visible To Its Owner(String)[1] | PASSED | 0.056 |
| DISCUSS-A1A7234A1C | Backend Integration | user | profile Edit Is Visible To Its Owner(String)[2] | PASSED | 0.023 |
| DISCUSS-D7003DEDC8 | Backend Integration | user | searches Active Users And Omits Locked Accounts | PASSED | 0.042 |
| DISCUSS-20A62099F5 | Backend Integration | media | should Upload Read And Delete Private Object | PASSED | 10.917 |
| DISCUSS-2FFD3F8453 | Backend Integration | redis | should Lock After Five Wrong Attempts And Keep Purposes Isolated | PASSED | 1.12 |
| DISCUSS-F0299A3FD6 | Backend Integration | redis | should Persist Expiry Cooldown And Consume Only Once | PASSED | 0.048 |
| DISCUSS-86881EBDCE | Backend Integration | repository | transfer Ownership Rolls Back All Three Rows When Enclosing Workflow Fails | PASSED | 0.193 |
| DISCUSS-E5CB88A296 | Backend Integration | repository | transfer Ownership Commits Community And Both Membership Roles Together | PASSED | 0.139 |
| DISCUSS-E95A3D095A | Backend Integration | repository | should Rollback Conversation When Transaction Fails | PASSED | 0.026 |
| DISCUSS-1F6844CF30 | Backend Integration | repository | should Enforce One Direct Conversation Across Independent Transactions | PASSED | 0.664 |
| DISCUSS-A04D1C6867 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[1] | PASSED | 0.003 |
| DISCUSS-099C1E1D53 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[2] | PASSED | 0.002 |
| DISCUSS-13020F0E39 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[3] | PASSED | 0.002 |
| DISCUSS-FAE6914B2C | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[4] | PASSED | 0.001 |
| DISCUSS-51C3A5318F | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[5] | PASSED | 0.001 |
| DISCUSS-0576C66F2F | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[6] | PASSED | 0.002 |
| DISCUSS-1F40AEEFF0 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[7] | PASSED | 0.001 |
| DISCUSS-BC7101F76B | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[8] | PASSED | 0.003 |
| DISCUSS-BCE287E44E | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[9] | PASSED | 0.001 |
| DISCUSS-AD38CA3377 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[10] | PASSED | 0.001 |
| DISCUSS-9E061E1411 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[11] | PASSED | 0.0 |
| DISCUSS-E6D2F8F141 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[12] | PASSED | 0.001 |
| DISCUSS-F292567FB8 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[13] | PASSED | 0.001 |
| DISCUSS-D56E6CECFB | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[14] | PASSED | 0.0 |
| DISCUSS-1533139793 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[15] | PASSED | 0.0 |
| DISCUSS-4099E22DA5 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[16] | PASSED | 0.002 |
| DISCUSS-827BEB4A14 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[17] | PASSED | 0.001 |
| DISCUSS-019C21095D | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[18] | PASSED | 0.001 |
| DISCUSS-D9A411EB17 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[19] | PASSED | 0.001 |
| DISCUSS-672DAB1D07 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[20] | PASSED | 0.0 |
| DISCUSS-0F22864424 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[21] | PASSED | 0.001 |
| DISCUSS-F441B5B3D7 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[22] | PASSED | 0.0 |
| DISCUSS-B389441961 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[23] | PASSED | 0.0 |
| DISCUSS-8D1D75862E | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[24] | PASSED | 0.0 |
| DISCUSS-C2811B4CEC | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[25] | PASSED | 0.001 |
| DISCUSS-9BAFA787B7 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[26] | PASSED | 0.001 |
| DISCUSS-C3AA6A7DD1 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[27] | PASSED | 0.003 |
| DISCUSS-B0C5A49753 | Backend Integration | security | should Deny Ordinary Users At Every Admin Controller Route()[28] | PASSED | 0.001 |
| DISCUSS-437F7112EB | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[1] | PASSED | 0.001 |
| DISCUSS-20995B34AF | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[2] | PASSED | 0.001 |
| DISCUSS-795D37CB7E | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[3] | PASSED | 0.001 |
| DISCUSS-6E3E98AE1C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[4] | PASSED | 0.001 |
| DISCUSS-4AB352A29A | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[5] | PASSED | 0.001 |
| DISCUSS-837F963276 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[6] | PASSED | 0.001 |
| DISCUSS-65936AA838 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[7] | PASSED | 0.001 |
| DISCUSS-C56E64C7DB | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[8] | PASSED | 0.0 |
| DISCUSS-07EFC8434D | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[9] | PASSED | 0.0 |
| DISCUSS-DA6BA1B063 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[10] | PASSED | 0.001 |
| DISCUSS-97F84C492D | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[11] | PASSED | 0.0 |
| DISCUSS-4C2813FEA0 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[12] | PASSED | 0.0 |
| DISCUSS-283DA4F6C4 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[13] | PASSED | 0.001 |
| DISCUSS-F8A8BABED4 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[14] | PASSED | 0.0 |
| DISCUSS-4A57F49D10 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[15] | PASSED | 0.0 |
| DISCUSS-DAB35C73D5 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[16] | PASSED | 0.001 |
| DISCUSS-9A3ACE1A82 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[17] | PASSED | 0.0 |
| DISCUSS-75D0C3691D | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[18] | PASSED | 0.0 |
| DISCUSS-0DCEE40721 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[19] | PASSED | 0.0 |
| DISCUSS-5F05B50B6C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[20] | PASSED | 0.001 |
| DISCUSS-6C8D8C9A54 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[21] | PASSED | 0.001 |
| DISCUSS-4D615D3669 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[22] | PASSED | 0.002 |
| DISCUSS-C66532AC89 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[23] | PASSED | 0.002 |
| DISCUSS-1B17C40AB0 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[24] | PASSED | 0.001 |
| DISCUSS-29E1CE8D62 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[25] | PASSED | 0.001 |
| DISCUSS-BE13402604 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[26] | PASSED | 0.001 |
| DISCUSS-94D3AE01EA | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[27] | PASSED | 0.001 |
| DISCUSS-DDC459D45F | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[28] | PASSED | 0.001 |
| DISCUSS-6A4B13BE14 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[29] | PASSED | 0.0 |
| DISCUSS-7157AFEA0F | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[30] | PASSED | 0.0 |
| DISCUSS-46D54CC33A | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[31] | PASSED | 0.0 |
| DISCUSS-FCD3FBC267 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[32] | PASSED | 0.002 |
| DISCUSS-C43B7B0713 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[33] | PASSED | 0.001 |
| DISCUSS-8F2464C4BC | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[34] | PASSED | 0.001 |
| DISCUSS-462096CE4B | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[35] | PASSED | 0.002 |
| DISCUSS-3F40B32718 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[36] | PASSED | 0.002 |
| DISCUSS-5A05E9C9BF | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[37] | PASSED | 0.001 |
| DISCUSS-3EABB34AAE | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[38] | PASSED | 0.001 |
| DISCUSS-F4E751CBAD | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[39] | PASSED | 0.0 |
| DISCUSS-136CEC4ED0 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[40] | PASSED | 0.002 |
| DISCUSS-40FACA0456 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[41] | PASSED | 0.002 |
| DISCUSS-EB439CB119 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[42] | PASSED | 0.001 |
| DISCUSS-91282948CE | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[43] | PASSED | 0.002 |
| DISCUSS-52CCD603C8 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[44] | PASSED | 0.001 |
| DISCUSS-A64C1F925C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[45] | PASSED | 0.002 |
| DISCUSS-339A75738F | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[46] | PASSED | 0.001 |
| DISCUSS-D8342346F7 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[47] | PASSED | 0.001 |
| DISCUSS-5376DA1E2C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[48] | PASSED | 0.001 |
| DISCUSS-A0813E38AA | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[49] | PASSED | 0.0 |
| DISCUSS-AECF76C394 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[50] | PASSED | 0.001 |
| DISCUSS-0C62DD1C56 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[51] | PASSED | 0.001 |
| DISCUSS-DC8C487C1B | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[52] | PASSED | 0.002 |
| DISCUSS-62C3166F14 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[53] | PASSED | 0.001 |
| DISCUSS-076826B032 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[54] | PASSED | 0.001 |
| DISCUSS-C8F26FE3CF | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[55] | PASSED | 0.001 |
| DISCUSS-44171DE336 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[56] | PASSED | 0.0 |
| DISCUSS-0798B9BF63 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[57] | PASSED | 0.001 |
| DISCUSS-5A5FD262FF | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[58] | PASSED | 0.001 |
| DISCUSS-C7163D9CD1 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[59] | PASSED | 0.001 |
| DISCUSS-44E6C8D385 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[60] | PASSED | 0.002 |
| DISCUSS-31603C3A3A | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[61] | PASSED | 0.001 |
| DISCUSS-2FFAEAA29E | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[62] | PASSED | 0.001 |
| DISCUSS-CD8AD071CC | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[63] | PASSED | 0.003 |
| DISCUSS-05E2D0B4B0 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[64] | PASSED | 0.001 |
| DISCUSS-4B8E7D6FB8 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[65] | PASSED | 0.001 |
| DISCUSS-10111E3125 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[66] | PASSED | 0.001 |
| DISCUSS-A418C5D487 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[67] | PASSED | 0.002 |
| DISCUSS-F7D9D2852C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[68] | PASSED | 0.001 |
| DISCUSS-032EAEF73E | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[69] | PASSED | 0.002 |
| DISCUSS-ED74AE7C42 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[70] | PASSED | 0.001 |
| DISCUSS-FEF468A990 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[71] | PASSED | 0.001 |
| DISCUSS-5AFB491AFE | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[72] | PASSED | 0.002 |
| DISCUSS-C1E87558A3 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[73] | PASSED | 0.002 |
| DISCUSS-C94C061FFB | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[74] | PASSED | 0.002 |
| DISCUSS-0B0C96DE3A | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[75] | PASSED | 0.0 |
| DISCUSS-168F2D317D | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[76] | PASSED | 0.001 |
| DISCUSS-48320294CC | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[77] | PASSED | 0.001 |
| DISCUSS-E06D7538FA | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[78] | PASSED | 0.001 |
| DISCUSS-7985BAFF3A | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[79] | PASSED | 0.001 |
| DISCUSS-77A08B6653 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[80] | PASSED | 0.002 |
| DISCUSS-5383B15564 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[81] | PASSED | 0.002 |
| DISCUSS-40FAEEE81B | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[82] | PASSED | 0.001 |
| DISCUSS-FFB20972D7 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[83] | PASSED | 0.0 |
| DISCUSS-537443C49C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[84] | PASSED | 0.001 |
| DISCUSS-4CC053B749 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[85] | PASSED | 0.001 |
| DISCUSS-27ABD16AA9 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[86] | PASSED | 0.001 |
| DISCUSS-498817DBB5 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[87] | PASSED | 0.001 |
| DISCUSS-3CB91F8313 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[88] | PASSED | 0.001 |
| DISCUSS-85CA77C594 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[89] | PASSED | 0.001 |
| DISCUSS-1DDFE4A22B | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[90] | PASSED | 0.003 |
| DISCUSS-CC5B3A5CFC | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[91] | PASSED | 0.001 |
| DISCUSS-6ADBAA8D59 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[92] | PASSED | 0.001 |
| DISCUSS-96CC6D42ED | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[93] | PASSED | 0.001 |
| DISCUSS-2F26179774 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[94] | PASSED | 0.001 |
| DISCUSS-906DA2CAAE | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[95] | PASSED | 0.0 |
| DISCUSS-60F7031225 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[96] | PASSED | 0.0 |
| DISCUSS-9B0A27DBB3 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[97] | PASSED | 0.001 |
| DISCUSS-B111491001 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[98] | PASSED | 0.001 |
| DISCUSS-6331975D9A | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[99] | PASSED | 0.0 |
| DISCUSS-8BAA37B278 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[100] | PASSED | 0.001 |
| DISCUSS-DBD9F8EF95 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[101] | PASSED | 0.0 |
| DISCUSS-0C92D0D020 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[102] | PASSED | 0.001 |
| DISCUSS-FC4BEB01FB | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[103] | PASSED | 0.001 |
| DISCUSS-2793821B43 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[104] | PASSED | 0.001 |
| DISCUSS-3C87298CEE | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[105] | PASSED | 0.0 |
| DISCUSS-72EB6F2E83 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[106] | PASSED | 0.002 |
| DISCUSS-F251E4124C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[107] | PASSED | 0.001 |
| DISCUSS-83CEBCD360 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[108] | PASSED | 0.001 |
| DISCUSS-5A7E8E56F4 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[109] | PASSED | 0.001 |
| DISCUSS-AF80323F84 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[110] | PASSED | 0.0 |
| DISCUSS-5366F24C35 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[111] | PASSED | 0.0 |
| DISCUSS-02F0AF6F72 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[112] | PASSED | 0.0 |
| DISCUSS-D7A8964B7C | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[113] | PASSED | 0.0 |
| DISCUSS-B995FFB42B | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[114] | PASSED | 0.001 |
| DISCUSS-34B96B6F92 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[115] | PASSED | 0.001 |
| DISCUSS-ED13FFB66E | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[116] | PASSED | 0.0 |
| DISCUSS-219888D85D | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[117] | PASSED | 0.0 |
| DISCUSS-F6E1FBDAB7 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[118] | PASSED | 0.001 |
| DISCUSS-30AFE41ED2 | Backend Integration | security | should Reject Anonymous Requests To Every Protected Controller Route()[119] | PASSED | 0.0 |
| DISCUSS-6CF4D16D64 | Backend E2E | workflows | should Restrict Admin Access And Enforce Community Lock Until Unlock | PASSED | 3.694 |
| DISCUSS-2BD8E0D44D | Backend E2E | workflows | should Register Verify Login Refresh And Logout Through Http | PASSED | 0.999 |
| DISCUSS-E4E9DF7060 | Backend E2E | workflows | should Deliver Chat Events After Authenticated Web Socket Handshake | FAILED | 0.691 |
| DISCUSS-01DCFF5A39 | Backend E2E | workflows | should Deduplicate Retried Messages And Expose History To Recipient | PASSED | 1.418 |
| DISCUSS-D803AD63DB | Backend E2E | workflows | should Create Reply Edit And Delete Comment With Author Permissions | PASSED | 1.322 |
| DISCUSS-F956D72844 | Backend E2E | workflows | should Approve Private Member Promote Moderator And Transfer Ownership | PASSED | 1.277 |
| DISCUSS-9D92718862 | Backend E2E | workflows | should Create Join And Leave Public Community | PASSED | 0.813 |
| DISCUSS-1DADC9A12F | Backend E2E | workflows | should Publish Comment Notify And Review Report Across Community Roles | PASSED | 1.513 |
| DISCUSS-BAB30C6ABF | Backend E2E | workflows | should Upload Avatar Persist Its Url And Read Real Stored Image | PASSED | 3.223 |
| DISCUSS-5A701D2116 | Backend E2E | workflows | should Deliver Comment Notification And Allow Only Recipient To Read And Clear It | PASSED | 1.293 |
| DISCUSS-3221C42C9F | Backend E2E | workflows | should Publish Edit Save Delete And Restore Own Post | PASSED | 1.014 |
| DISCUSS-628DA6907F | Backend E2E | workflows | should Reject Duplicate Report And Expose Community Review To Reporter | PASSED | 0.823 |
| DISCUSS-68A54B3D34 | Backend E2E | workflows | should Update Authors Reputation When Peer Changes And Removes Vote | PASSED | 1.087 |
| DISCUSS-594DF22EFE | Backend E2E | workflows | should Update Profile And Hide Private Fields From Another Account | PASSED | 0.909 |
| DISCUSS-72054D4D67 | Frontend Integration | api | updates only the selected profile privacy settings | PASSED | 0.018663000000000464 |
| DISCUSS-5A15B2AAD7 | Frontend Integration | api | encodes community names and sends the join approval decision | PASSED | 0.002450199999999313 |
| DISCUSS-76710224EF | Frontend Integration | api | pins, unpins and removes the vote on a post using the appropriate methods | PASSED | 0.003602200000001176 |
| DISCUSS-A675458F97 | Frontend Integration | api | sends comment metadata and images as multipart without forcing a content type | PASSED | 0.0061136000000005875 |
| DISCUSS-40EBC49AA4 | Frontend Integration | api | rejects invalid report target IDs before sending a request | PASSED | 0.002127700000000914 |
| DISCUSS-9BA9A4987E | Frontend Integration | api | sends notification actions and accepts responses with no body | PASSED | 0.0032782999999999445 |
| DISCUSS-FAAC8CB8B1 | Frontend Integration | api | uses the admin lock endpoint and surfaces a forbidden result | PASSED | 0.0025447000000003756 |
| DISCUSS-77539D8825 | Frontend Integration | api | refreshes an expired session and retries the original request | PASSED | 0.014841300000000047 |
| DISCUSS-EF934DEC28 | Frontend Integration | api | sends a chat reply and preserves the client id across multipart retries | PASSED | 0.010257300000001123 |
| DISCUSS-AE90816A75 | Frontend Integration | api | routes message reports without exposing chat history through the report endpoint | PASSED | 0.006879399999999805 |
| DISCUSS-09410B4BF4 | Frontend Integration | api | opens My Reports with the matching type and outcome for every reviewed report | PASSED | 0.0036283999999996014 |
| DISCUSS-97F549D6D1 | Frontend Integration | api | preserves comment list, reply, edit, delete and vote API requests | PASSED | 0.0037366999999994734 |
| DISCUSS-2863645D42 | Frontend Integration | report | maps the saved report response and publishes it to the store | PASSED | 0.20547030000000086 |
| DISCUSS-A4EC1D6B0E | Frontend Integration | report | retains the previous state when the server rejects a duplicate report | PASSED | 0.04882419999999911 |
| DISCUSS-BC3AB5EAF9 | Frontend Integration | auth | redirects an anonymous user to login | PASSED | 0.17209720000000014 |
| DISCUSS-007FC93AA2 | Frontend Integration | auth | renders the protected page for an authenticated session | PASSED | 0.014140699999999925 |
| DISCUSS-566A8AD7ED | Frontend Integration | auth | waits during session restoration | PASSED | 0.014504899999999907 |
| DISCUSS-9C7612D734 | Frontend Integration | auth | lets the user retry a failed session lookup | PASSED | 0.3926795000000002 |
| DISCUSS-DD7E26D6B9 | Frontend Unit | stores | defaults to enabled and isolates preferences between accounts | PASSED | 0.009058399999999892 |
| DISCUSS-CA7264860D | Frontend Unit | stores | retains the current tab preference if storage cannot be written | PASSED | 0.005394099999999525 |
| DISCUSS-AF0570A082 | Frontend Unit | utils | handles an empty post and a single root | PASSED | 0.00551050000000032 |
| DISCUSS-2B8CC600AD | Frontend Unit | utils | prioritizes the earliest visible author root even outside the first display batch | PASSED | 0.029076100000000223 |
| DISCUSS-E319B9AAF2 | Frontend Unit | utils | falls back to the earliest valid root and never treats an author reply as a root | PASSED | 0.0006270999999997002 |
| DISCUSS-F1C21E4F90 | Frontend Unit | utils | filters hidden nodes and preserves visible descendants and deep-link ancestry | PASSED | 0.009974599999999554 |
| DISCUSS-48643B74A0 | Frontend Unit | utils | displays bounded batches without duplicates and keeps a just-sent comment reachable | PASSED | 0.0012242000000005646 |
| DISCUSS-FB3B6B9369 | Frontend Unit | utils | sorts database timestamps with sub-millisecond precision before considering IDs | PASSED | 0.0005229999999992287 |
| DISCUSS-428F8E44BC | Frontend Unit | utils | parses search scope from   U/ alice  | PASSED | 0.0071618999999991505 |
| DISCUSS-BD8969529E | Frontend Unit | utils | parses search scope from c/ java  | PASSED | 0.0010031999999991967 |
| DISCUSS-F35A59C986 | Frontend Unit | utils | parses search scope from  hello  | PASSED | 0.0007871000000013737 |
| DISCUSS-5C52CDC6DF | Frontend Unit | utils | parses search scope from  | PASSED | 0.0012834000000002562 |
| DISCUSS-F7658F5D6D | Frontend Unit | utils | creates canonical safe paths from Vietnamese titles and encoded identifiers | PASSED | 0.01055069999999978 |
| DISCUSS-6F43868EF0 | Frontend Unit | utils | includes multipart overhead and metadata in the request size boundary | PASSED | 0.0057452000000012046 |
| DISCUSS-9E2FBA264E | Browser E2E | auth | logs in with a real account and restores its session after reload | PASSED | 8.602 |
| DISCUSS-FD365ED494 | Browser E2E | auth | keeps an invalid login on the form without issuing a session | PASSED | 3.381 |
| DISCUSS-8997AA21D6 | Browser E2E | chat | delivers a message between two independent browser accounts | FAILED | 12.56 |
| DISCUSS-232CC3BD94 | Browser E2E | community | creates a public community through the wizard and persists its owner | PASSED | 3.999 |

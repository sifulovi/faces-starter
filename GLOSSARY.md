# Bangla glossary

The Bangla words this app uses. Look here before translating something new, so one thing always has one name. When you add a
term, add it here and to `messages_bn.properties`.

## Style

- Address the user politely, with আপনি: `করুন`, `দিন`, `লিখুন`. Never `করো` or `কর`.
- Use the word people say at work. Common English words stay, in Bangla letters: পাসওয়ার্ড, ইমেইল, ড্যাশবোর্ড.
- Buttons are short. Main actions are requests (`সংরক্ষণ করুন`); small or repeated ones may be nouns (`সম্পাদনা`).
- Permissions and titles are nouns: `কর্মী দেখা`, not `কর্মী দেখুন`.
- Use Bangla digits in text: ৫ বার, ১৫ মিনিট. For values, `fmt` does this.
- Attach endings to a name or number with a hyphen: `{0}-এর তথ্য`. Counts take `টি` directly: `{0}টি অক্ষর`.
- End full sentences with `।`. Labels, buttons and titles have no full stop.

## People and access

| English | Bangla | Note |
|---|---|---|
| Employee | কর্মী | A person in the records |
| User | ব্যবহারকারী | A person who can sign in |
| Administrator | অ্যাডমিন | The person |
| Administration | প্রশাসন | The menu section |
| Account | অ্যাকাউন্ট | |
| Role | ভূমিকা | |
| Permission, access | অনুমতি | |
| Username | ইউজারনেম | Not ব্যবহারকারীর নাম |
| Full name | পুরো নাম | |
| Password | পাসওয়ার্ড | |
| Temporary password | অস্থায়ী পাসওয়ার্ড | |
| Sign in | সাইন ইন | Not লগইন |
| Sign out | সাইন আউট | Not লগআউট |
| Session | সেশন | |

## Roles and permissions

| English | Bangla | Note |
|---|---|---|
| A set of permissions | অনুমতির সমষ্টি | What a role is |
| Add role | ভূমিকা যোগ করুন | |
| Edit role | ভূমিকা সম্পাদনা | |
| Description | বিবরণ | |
| Everything | সবকিছু | All permissions |
| None | নেই | No roles or permissions |
| Your own role | নিজের ভূমিকা | |
| No access | অনুমতি নেই | |

### Permission names

Always nouns. A new one follows the same pattern: the thing, then দেখা, যোগ ও সম্পাদনা, মোছা or পরিচালনা.

| English | Bangla |
|---|---|
| View employees | কর্মী দেখা |
| Add and edit employees | কর্মী যোগ ও সম্পাদনা |
| Delete employees | কর্মী মোছা |
| Manage users | ব্যবহারকারী পরিচালনা |
| Manage roles | ভূমিকা পরিচালনা |

### Role names

Role names are stored in the database and look the same in both languages. Use these if you write about them in Bangla, or
want to rename them.

| English | Bangla |
|---|---|
| Administrator | অ্যাডমিন |
| HR Manager | এইচআর ম্যানেজার |
| Viewer | দর্শক |

## Sign-in and security

| English | Bangla | Note |
|---|---|---|
| Can sign in | সাইন ইন করতে পারবেন | |
| Sign in again | আবার সাইন ইন করুন | |
| Change password | পাসওয়ার্ড পরিবর্তন | |
| Current password | বর্তমান পাসওয়ার্ড | |
| New password | নতুন পাসওয়ার্ড | |
| Repeat new password | নতুন পাসওয়ার্ড আবার লিখুন | |
| Deactivate | নিষ্ক্রিয় করা | |
| Session expired | সেশন শেষ | |

## Employee records

| English | Bangla | Note |
|---|---|---|
| Record, details | তথ্য | |
| Name | নাম | |
| Email | ইমেইল | |
| Phone | ফোন | |
| Department | বিভাগ | |
| Designation | পদবি | |
| Joining date | যোগদানের তারিখ | |
| Monthly salary | মাসিক বেতন | One person |
| Monthly payroll | মোট মাসিক বেতন | Everyone together |
| Status | অবস্থা | |
| Hired | নিয়োগ | |
| Not provided | দেওয়া হয়নি | For an empty value |

### Departments

| English | Bangla |
|---|---|
| Engineering | প্রকৌশল |
| Finance | অর্থ |
| Human resources | মানবসম্পদ |
| Operations | অপারেশনস |
| Sales | বিক্রয় |
| Support | সাপোর্ট |

### Statuses

| English | Bangla |
|---|---|
| Active | সক্রিয় |
| On leave | ছুটিতে |
| Inactive | নিষ্ক্রিয় |
| Locked | লক করা |

## Actions

| English | Bangla | Note |
|---|---|---|
| Add | যোগ করুন | কর্মী যোগ করুন |
| Save | সংরক্ষণ করুন | |
| Edit | সম্পাদনা | |
| Change | পরিবর্তন | |
| Delete | মুছুন | As a noun: মোছা |
| Cancel | বাতিল | |
| Close | বন্ধ করুন | |
| Search | খুঁজুন | |
| Clear (filters) | ফিল্টার সরান | Not মুছুন, which means delete |
| Reset (password) | রিসেট | পাসওয়ার্ড রিসেট |
| Sort | সাজান | |
| Ascending, descending | ঊর্ধ্বক্রম, অধঃক্রম | |
| Choose, select | বাছাই করুন | |
| Submit | জমা দিন | |
| Back to list | তালিকায় ফিরুন | |
| Manage | পরিচালনা | |

## Screen and messages

| English | Bangla |
|---|---|
| Page | পেজ |
| Menu | মেনু |
| Dashboard | ড্যাশবোর্ড |
| List | তালিকা |
| Table | টেবিল |
| Row | সারি |
| Form | ফর্ম |
| Button | বাটন |
| Dialog | ডায়ালগ |
| Filter | ফিল্টার |
| Theme | থিম |
| Settings | সেটিংস |
| Report | রিপোর্ট |
| Actions (column) | কার্যক্রম |
| Message | বার্তা |
| Notification | নোটিফিকেশন |
| Warning | সতর্কতা |
| Error | ত্রুটি |
| Server | সার্ভার |

## Common sentences

| English | Bangla |
|---|---|
| {0} is required. | {0} দিতে হবে। |
| {0} was saved. | {0}-এর তথ্য সংরক্ষিত হয়েছে। |
| {0} was deleted. | {0}-এর তথ্য মুছে ফেলা হয়েছে। |
| At least {0} characters. | কমপক্ষে {0}টি অক্ষর। |
| This cannot be undone. | এটি আর ফেরত আনা যাবে না। |
| You do not have access | আপনার অনুমতি নেই |
| Page not found | পেজটি পাওয়া যায়নি |
| Something went wrong | একটি সমস্যা হয়েছে |
| You can only give permissions that you have yourself. | আপনি শুধু নিজের থাকা অনুমতিই দিতে পারবেন। |
| You cannot change this role. | আপনি এই ভূমিকা পরিবর্তন করতে পারবেন না। |
| The role {0} was saved. | {0} ভূমিকাটি সংরক্ষিত হয়েছে। |
| The role {0} was deleted. | {0} ভূমিকাটি মুছে ফেলা হয়েছে। |
| Another role already has this name. | এই নামে আরেকটি ভূমিকা আছে। |
| This user no longer exists. | এই ব্যবহারকারী আর নেই। |
| This is not your current password. | এটি আপনার বর্তমান পাসওয়ার্ড নয়। |
| Your session has expired | আপনার সেশন শেষ হয়ে গেছে |

## For later

The app does not use these yet. They are suggestions, so new features start with the same words. Move a term to its section
once the app uses it.

| English | Bangla | Note |
|---|---|---|
| Role name | ভূমিকার নাম | The form only says নাম now |
| Assign a role | ভূমিকা দিন | |
| Remove a role | ভূমিকা সরান | Not মুছুন, which deletes the role itself |
| Give permission | অনুমতি দিন | |
| Withdraw permission | অনুমতি বাতিল করুন | |
| Approve | অনুমোদন করুন | অনুমোদন is approval, অনুমতি is permission |
| Reject | প্রত্যাখ্যান করুন | |
| Pending | অপেক্ষমাণ | |
| Approved | অনুমোদিত | |
| Rejected | প্রত্যাখ্যাত | |
| Request | আবেদন | For leave and similar. A technical request is অনুরোধ |
| Leave | ছুটি | |
| Group, team | দল | |
| Branch | শাখা | |
| Activity log | কার্যক্রমের রেকর্ড | |
| Created by | তৈরি করেছেন | |
| Last changed | সর্বশেষ পরিবর্তন | |
| Last sign-in | সর্বশেষ সাইন ইন | |
| Download | ডাউনলোড | |
| Upload | আপলোড | |
| Print | প্রিন্ট | |

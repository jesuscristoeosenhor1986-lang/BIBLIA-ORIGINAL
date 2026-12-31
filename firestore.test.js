const { describe, it, before, after, beforeEach } = require('node:test');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'demo-no-project';
const ADMIN_EMAIL = 'erivaldosantosbacelar@gmail.com';
const ADMIN_UID = 'admin_uid_1';
const ALICE_UID = 'alice_uid_1';
const BOB_UID = 'bob_uid_1';
const PAST_DATE = new Date('2025-01-01T12:00:00Z');
const FUTURE_DATE = new Date('2099-01-01T12:00:00Z');

let testEnv;

function makeUserDoc(overrides = {}) {
  return {
    userId: ALICE_UID,
    email: 'alice@example.com',
    displayName: 'Alice Silva',
    photoUrl: 'https://example.com/alice.png',
    churchOrGroup: 'Igreja Central',
    accessNote: 'Estudo bíblico semanal',
    role: 'user',
    status: 'pending',
    createdAt: PAST_DATE,
    updatedAt: PAST_DATE,
    lastLoginAt: PAST_DATE,
    ...overrides
  };
}

describe('Bíblia Original — Firestore Security Rules', () => {
  before(async () => {
    const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host,
        port: Number(portStr),
        rules: fs.readFileSync('firestore.rules', 'utf8')
      }
    });
  });

  after(async () => {
    if (testEnv) {
      await testEnv.cleanup();
    }
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  it('denies all reads and writes for unauthenticated users', async () => {
    const unauth = testEnv.unauthenticatedContext().firestore();
    await assertFails(unauth.collection('users').doc(ALICE_UID).get());
    await assertFails(unauth.collection('users').get());
    await assertFails(unauth.collection('users').doc(ALICE_UID).set(makeUserDoc()));
    await assertFails(unauth.collection('app_config').doc('access').get());
    await assertFails(unauth.collection('admins').doc(ADMIN_UID).get());
  });

  it('allows a regular user to register as pending and read/update safe profile fields only', async () => {
    const alice = testEnv.authenticatedContext(ALICE_UID, {
      email: 'alice@example.com',
      email_verified: true
    }).firestore();

    await assertSucceeds(alice.collection('users').doc(ALICE_UID).set(makeUserDoc()));
    await assertSucceeds(alice.collection('users').doc(ALICE_UID).get());
    await assertSucceeds(alice.collection('users').doc(ALICE_UID).update({
      displayName: 'Alice Souza',
      churchOrGroup: 'Seminário Teológico',
      updatedAt: PAST_DATE
    }));

    // Cannot list users or read someone else's PII
    await assertFails(alice.collection('users').get());
    await assertFails(alice.collection('users').doc(BOB_UID).get());

    // Cannot escalate role, status, or set adminNote
    await assertFails(alice.collection('users').doc(ALICE_UID).update({
      role: 'admin',
      updatedAt: PAST_DATE
    }));
    await assertFails(alice.collection('users').doc(ALICE_UID).update({
      status: 'active',
      updatedAt: PAST_DATE
    }));
    await assertFails(alice.collection('users').doc(ALICE_UID).update({
      adminNote: 'autoaprovado',
      updatedAt: PAST_DATE
    }));
  });

  it('blocks privilege escalation, spoofing, ghost fields, and future timestamps on create', async () => {
    const alice = testEnv.authenticatedContext(ALICE_UID, {
      email: 'alice@example.com',
      email_verified: true
    }).firestore();

    // Trying to self-assign admin
    await assertFails(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({ role: 'admin' })));
    // Trying to self-activate while requireApproval config is missing (defaults to pending)
    await assertFails(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({ status: 'active' })));
    // Trying to spoof another email
    await assertFails(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({ email: 'fake@example.com' })));
    // Trying to inject ghost field
    await assertFails(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({ isSuperAdmin: true })));
    // Trying future timestamp
    await assertFails(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({ createdAt: FUTURE_DATE })));
    // Trying javascript: photoUrl
    await assertFails(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({ photoUrl: 'javascript:alert(1)' })));

    // Unverified bootstrap admin email spoofing must fail
    const spoofedAdmin = testEnv.authenticatedContext('spoof_uid', {
      email: ADMIN_EMAIL,
      email_verified: false
    }).firestore();
    await assertFails(spoofedAdmin.collection('users').doc('spoof_uid').set(makeUserDoc({
      userId: 'spoof_uid',
      email: ADMIN_EMAIL,
      role: 'admin',
      status: 'active'
    })));
    await assertFails(spoofedAdmin.collection('admins').doc('spoof_uid').set({
      userId: 'spoof_uid',
      email: ADMIN_EMAIL,
      grantedBy: 'spoof_uid',
      createdAt: PAST_DATE
    }));
  });

  it('allows verified bootstrap admin to manage users, roles, and access config', async () => {
    const admin = testEnv.authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true
    }).firestore();

    // Admin creates own profile and admin registry entry
    await assertSucceeds(admin.collection('users').doc(ADMIN_UID).set(makeUserDoc({
      userId: ADMIN_UID,
      email: ADMIN_EMAIL,
      displayName: 'Erivaldo Bacelar',
      role: 'admin',
      status: 'active'
    })));
    await assertSucceeds(admin.collection('admins').doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      email: ADMIN_EMAIL,
      grantedBy: ADMIN_UID,
      createdAt: PAST_DATE
    }));

    // Admin cannot block, demote, or delete self
    await assertFails(admin.collection('users').doc(ADMIN_UID).update({
      status: 'blocked',
      updatedAt: PAST_DATE
    }));
    await assertFails(admin.collection('users').doc(ADMIN_UID).update({
      role: 'user',
      updatedAt: PAST_DATE
    }));
    await assertFails(admin.collection('users').doc(ADMIN_UID).delete());
    await assertFails(admin.collection('admins').doc(ADMIN_UID).delete());

    // Seed Bob as pending
    const bob = testEnv.authenticatedContext(BOB_UID, {
      email: 'bob@example.com',
      email_verified: true
    }).firestore();
    await assertSucceeds(bob.collection('users').doc(BOB_UID).set(makeUserDoc({
      userId: BOB_UID,
      email: 'bob@example.com',
      displayName: 'Bob Santos'
    })));

    // Admin lists users and approves Bob + adds note
    await assertSucceeds(admin.collection('users').get());
    await assertSucceeds(admin.collection('users').doc(BOB_UID).update({
      status: 'active',
      adminNote: 'Aprovado pela liderança',
      updatedAt: PAST_DATE
    }));

    // Admin promotes Bob to admin via /admins registry
    await assertSucceeds(admin.collection('admins').doc(BOB_UID).set({
      userId: BOB_UID,
      email: 'bob@example.com',
      grantedBy: ADMIN_UID,
      createdAt: PAST_DATE
    }));
    await assertSucceeds(admin.collection('users').doc(BOB_UID).update({
      role: 'admin',
      updatedAt: PAST_DATE
    }));

    // Bob can now list users and update access config
    await assertSucceeds(bob.collection('users').get());
    await assertSucceeds(admin.collection('app_config').doc('access').set({
      requireApproval: false,
      welcomeMessage: 'Bem-vindo!',
      updatedBy: ADMIN_UID,
      updatedAt: PAST_DATE
    }));

    // Non-admin can read config but cannot write config
    const alice = testEnv.authenticatedContext(ALICE_UID, {
      email: 'alice@example.com',
      email_verified: true
    }).firestore();
    await assertSucceeds(alice.collection('app_config').doc('access').get());
    await assertFails(alice.collection('app_config').doc('access').set({
      requireApproval: false,
      updatedBy: ALICE_UID,
      updatedAt: PAST_DATE
    }));
    // List on app_config is denied
    await assertFails(alice.collection('app_config').get());

    // When requireApproval == false, new user may register directly as active (role must stay 'user')
    await assertSucceeds(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({
      status: 'active',
      role: 'user'
    })));

    // Admin can delete another user
    await assertSucceeds(admin.collection('users').doc(ALICE_UID).delete());
  });

  it('allows mixed-case verified bootstrap admin email to self-heal from pending/user to admin/active', async () => {
    const mixedEmail = 'ErivaldoSantosBacelar@gmail.com';
    const uid = 'bootstrap_mixed_uid';

    // Simulate a previously saved pending/user doc via admin bypass
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection('users').doc(uid).set(makeUserDoc({
        userId: uid,
        email: mixedEmail,
        displayName: 'Erivaldo',
        role: 'user',
        status: 'pending'
      }));
    });

    const bootstrap = testEnv.authenticatedContext(uid, {
      email: mixedEmail,
      email_verified: true
    }).firestore();

    // Bootstrap admin self-heals to admin/active and creates /admins doc
    await assertSucceeds(bootstrap.collection('users').doc(uid).update({
      role: 'admin',
      status: 'active',
      updatedAt: PAST_DATE
    }));
    await assertSucceeds(bootstrap.collection('admins').doc(uid).set({
      userId: uid,
      email: mixedEmail,
      grantedBy: uid,
      createdAt: PAST_DATE
    }));

    // Still cannot demote/block self
    await assertFails(bootstrap.collection('users').doc(uid).update({
      role: 'user',
      updatedAt: PAST_DATE
    }));
    await assertFails(bootstrap.collection('users').doc(uid).update({
      status: 'blocked',
      updatedAt: PAST_DATE
    }));
  });

  it('allows bootstrap admin to repair a legacy/malformed own doc while keeping non-admins blocked from escalation', async () => {
    const uid = 'bootstrap_legacy_uid';

    // Simulate legacy malformed doc (missing userId/createdAt, null optional fields, extra legacy field, uppercase email)
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection('users').doc(uid).set({
        email: 'ERIVALDOSANTOSBACELAR@GMAIL.COM',
        displayName: 'erivaldo santos',
        photoUrl: null,
        churchOrGroup: null,
        legacyField: 'old_value',
        role: 'user',
        status: 'pending'
      });
    });

    const bootstrap = testEnv.authenticatedContext(uid, {
      email: ADMIN_EMAIL,
      email_verified: true
    }).firestore();

    // Full clean set() repairs the legacy doc into valid admin/active profile
    await assertSucceeds(bootstrap.collection('users').doc(uid).set({
      userId: uid,
      email: ADMIN_EMAIL,
      displayName: 'erivaldo santos',
      photoUrl: 'https://lh3.googleusercontent.com/a/example=s96-c',
      role: 'admin',
      status: 'active',
      createdAt: PAST_DATE,
      updatedAt: PAST_DATE,
      lastLoginAt: PAST_DATE
    }));

    // Cannot spoof another email even during self-repair
    await assertFails(bootstrap.collection('users').doc(uid).set({
      userId: uid,
      email: 'other@example.com',
      displayName: 'erivaldo santos',
      role: 'admin',
      status: 'active',
      createdAt: PAST_DATE,
      updatedAt: PAST_DATE
    }));

    // Regular user still cannot repair themselves into admin
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection('users').doc(ALICE_UID).set({
        email: 'alice@example.com',
        displayName: 'Alice',
        role: 'user',
        status: 'pending',
        photoUrl: null
      });
    });
    const alice = testEnv.authenticatedContext(ALICE_UID, {
      email: 'alice@example.com',
      email_verified: true
    }).firestore();
    await assertFails(alice.collection('users').doc(ALICE_UID).set(makeUserDoc({
      role: 'admin',
      status: 'active'
    })));
  });
});

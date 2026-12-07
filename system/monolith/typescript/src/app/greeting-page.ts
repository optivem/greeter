/**
 * The greeting page: a user id input, a Greet button, and the result as a notification. It is plain HTML with an
 * inline script, set as one block: React never hydrates inside it, so a click before hydration finishes still works
 * and a notification the script adds is never wiped by a hydration pass.
 */
export const GREETING_PAGE_HTML = `
<div id="notifications"></div>

<section class="market-panel p-4">
  <h1 class="h2 mb-1">Greet a user</h1>
  <p class="text-body-secondary mb-4">Enter a user id to be greeted by name.</p>
  <form id="greetForm">
    <div class="mb-3">
      <label for="userId" class="form-label market-label">User id</label>
      <input type="text" class="form-control" id="userId" inputmode="numeric"
             placeholder="Enter user id (e.g. 1)" aria-label="User Id">
    </div>
    <div class="d-grid mt-2">
      <button type="submit" class="btn btn-primary btn-lg" id="greetBtn" aria-label="Greet">Greet</button>
    </div>
  </form>
</section>

<script>
  if (!window._notificationCounter) window._notificationCounter = 0;

  function escapeHtml(text) {
    var div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
  }

  document.getElementById('greetForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    var greetBtn = document.getElementById('greetBtn');
    var notifications = document.getElementById('notifications');
    var userId = document.getElementById('userId').value.trim();

    window._notificationCounter++;
    var nid = window._notificationCounter;

    greetBtn.disabled = true;
    notifications.innerHTML = '';

    try {
      var response = await fetch('/api/greetings/' + encodeURIComponent(userId));
      var data = await response.json();

      if (response.ok) {
        notifications.innerHTML = '<div class="notification success" role="alert" data-notification-id="' + nid + '">' + escapeHtml(data.message) + '</div>';
      } else {
        var errorHtml = '<div class="notification error" role="alert" data-notification-id="' + nid + '">';
        errorHtml += '<div class="error-message">' + escapeHtml(data.detail || 'An error occurred') + '</div>';
        if (data.errors && data.errors.length > 0) {
          data.errors.forEach(function (err) {
            var fieldPart = err.field ? err.field + ': ' : '';
            errorHtml += '<div class="field-error">' + escapeHtml(fieldPart + err.message) + '</div>';
          });
        }
        errorHtml += '</div>';
        notifications.innerHTML = errorHtml;
      }
    } catch (err) {
      notifications.innerHTML = '<div class="notification error" role="alert" data-notification-id="' + nid + '"><div class="error-message">Network error: ' + escapeHtml(err.message) + '</div></div>';
    } finally {
      greetBtn.disabled = false;
    }
  });
</script>
`;

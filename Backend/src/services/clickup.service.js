import axios from "axios";

const CLICKUP_API_BASE = "https://api.clickup.com/api/v2";

/**
 * Lấy Authorization URL cho ClickUp OAuth
 * @param {string} clientId - ClickUp Client ID
 * @param {string} redirectUri - Redirect URI
 * @returns {string} - Authorization URL
 */
export const getClickUpAuthUrl = (clientId, redirectUri) => {
  const params = new URLSearchParams({
    client_id: clientId,
    redirect_uri: redirectUri,
  });

  return `https://app.clickup.com/api?${params.toString()}`;
};

/**
 * Đổi authorization code lấy access token
 * @param {string} code - Authorization code từ ClickUp
 * @param {string} clientId - ClickUp Client ID
 * @param {string} clientSecret - ClickUp Client Secret
 * @returns {Promise<object>} - Token data { access_token }
 */
export const exchangeCodeForToken = async (code, clientId, clientSecret) => {
  try {
    const response = await axios.post(
      `${CLICKUP_API_BASE}/oauth/token`,
      {
        client_id: clientId,
        client_secret: clientSecret,
        code: code,
      },
      {
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    return response.data;
  } catch (error) {
    console.error("❌ ClickUp exchangeCodeForToken error:", error.response?.data || error.message);
    throw new Error("Không thể lấy access token từ ClickUp");
  }
};

/**
 * Lấy thông tin user và teams từ ClickUp
 * @param {string} accessToken - ClickUp access token
 * @returns {Promise<object>} - User info và teams
 */
export const getAuthorizedUser = async (accessToken) => {
  try {
    const response = await axios.get(`${CLICKUP_API_BASE}/user`, {
      headers: {
        Authorization: accessToken,
      },
    });

    return response.data.user;
  } catch (error) {
    console.error("❌ ClickUp getAuthorizedUser error:", error.response?.data || error.message);
    throw new Error("Không thể lấy thông tin user từ ClickUp");
  }
};

/**
 * Lấy danh sách teams (workspaces) của user
 * @param {string} accessToken - ClickUp access token
 * @returns {Promise<Array>} - Danh sách teams
 */
export const getTeams = async (accessToken) => {
  try {
    const response = await axios.get(`${CLICKUP_API_BASE}/team`, {
      headers: {
        Authorization: accessToken,
      },
    });

    return response.data.teams;
  } catch (error) {
    console.error("❌ ClickUp getTeams error:", error.response?.data || error.message);
    throw new Error("Không thể lấy danh sách teams từ ClickUp");
  }
};

/**
 * Lấy danh sách spaces trong một team
 * @param {string} accessToken - ClickUp access token
 * @param {string} teamId - Team ID
 * @returns {Promise<Array>} - Danh sách spaces
 */
export const getSpaces = async (accessToken, teamId) => {
  try {
    const response = await axios.get(`${CLICKUP_API_BASE}/team/${teamId}/space`, {
      headers: {
        Authorization: accessToken,
      },
    });

    return response.data.spaces;
  } catch (error) {
    console.error("❌ ClickUp getSpaces error:", error.response?.data || error.message);
    throw new Error("Không thể lấy danh sách spaces từ ClickUp");
  }
};

/**
 * Lấy danh sách tasks từ một team
 * @param {string} accessToken - ClickUp access token
 * @param {string} teamId - Team ID
 * @param {object} options - Query options
 * @returns {Promise<Array>} - Danh sách tasks (giới hạn 10 tasks)
 */
export const getTasksFromTeam = async (accessToken, teamId, options = {}) => {
  try {
    const params = new URLSearchParams({
      archived: "false",
      subtasks: "true",
      page: "0",
      order_by: "updated",
      reverse: "true",
      ...options,
    });

    const response = await axios.get(
      `${CLICKUP_API_BASE}/team/${teamId}/task?${params.toString()}`,
      {
        headers: {
          Authorization: accessToken,
        },
      }
    );

    const tasks = response.data.tasks || [];
    
    // Giới hạn chỉ lấy 10 tasks mới nhất
    return tasks.slice(0, 10);
  } catch (error) {
    console.error("❌ ClickUp getTasksFromTeam error:", error.response?.data || error.message);
    throw new Error("Không thể lấy tasks từ ClickUp");
  }
};

/**
 * Lấy danh sách tasks từ một list
 * @param {string} accessToken - ClickUp access token
 * @param {string} listId - List ID
 * @returns {Promise<Array>} - Danh sách tasks
 */
export const getTasksFromList = async (accessToken, listId) => {
  try {
    const response = await axios.get(
      `${CLICKUP_API_BASE}/list/${listId}/task?archived=false`,
      {
        headers: {
          Authorization: accessToken,
        },
      }
    );

    return response.data.tasks || [];
  } catch (error) {
    console.error("❌ ClickUp getTasksFromList error:", error.response?.data || error.message);
    throw new Error("Không thể lấy tasks từ list");
  }
};

/**
 * Map priority từ ClickUp sang database schema
 * @param {object} priority - ClickUp priority object
 * @returns {string} - 'high', 'medium', 'low'
 */
const mapPriority = (priority) => {
  if (!priority) return "medium";

  const priorityValue = parseInt(priority.priority);
  if (priorityValue === 1 || priorityValue === 2) return "high";
  if (priorityValue === 3) return "medium";
  if (priorityValue === 4) return "low";

  return "medium";
};

/**
 * Map ClickUp task sang database schema
 * @param {object} clickupTask - ClickUp task object
 * @param {string} userId - User ID trong database
 * @returns {object} - Task object cho database
 */
export const mapClickUpTaskToDb = (clickupTask, userId) => {
  return {
    // task_id sẽ tự generate UUID bởi database (uuid_generate_v4())
    task_id_platfrom: `clickup_${clickupTask.id}`,
    user_id: userId,
    description: clickupTask.name || "",
    priority: mapPriority(clickupTask.priority),
    assignee: clickupTask.assignees?.[0]?.username || null,
    reporter: clickupTask.creator?.username || null,
    created_at: new Date(parseInt(clickupTask.date_created)),
    updated_at: new Date(),
  };
};

/**
 * Lấy tất cả tasks từ ClickUp workspace và map sang database schema
 * @param {string} accessToken - ClickUp access token
 * @param {string} teamId - Team ID
 * @param {string} userId - User ID trong database
 * @returns {Promise<Array>} - Danh sách tasks đã map
 */
export const fetchAndMapTasks = async (accessToken, teamId, userId) => {
  try {
    // Lấy tasks từ team
    const tasks = await getTasksFromTeam(accessToken, teamId);

    // Map sang database schema
    const mappedTasks = tasks.map((task) => mapClickUpTaskToDb(task, userId));

    return mappedTasks;
  } catch (error) {
    console.error("❌ fetchAndMapTasks error:", error.message);
    throw error;
  }
};

